package zuul.web;

import zuul.core.Game;
import zuul.core.GameContext;
import zuul.core.GameFactory;
import zuul.custom.CustomBattleState;
import zuul.ending.FinalChoice;
import zuul.ending.FinalChoiceType;
import zuul.item.Item;
import zuul.item.ItemRegistry;
import zuul.minigame.api.MiniGameResult;
import zuul.minigame.api.MiniGameViewState;
import zuul.state.GamePhase;
import zuul.world.Direction;
import zuul.world.Room;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class GameSessionService {

    private static final int MAX_LOGS = 10;
    private final GameFactory factory;
    private final Path saveDirectory;
    private final Path legacyBossPath;
    private final Path customChapterDirectory;
    private final BufferGameOutput output = new BufferGameOutput();
    private final List<String> logs = new ArrayList<>();
    private final Set<String> visitedRoomIds = new LinkedHashSet<>();
    private final ItemRegistry itemRegistry = ItemRegistry.defaults();
    private Game game;

    public GameSessionService(Path dataDirectory, Path customChapterDirectory) {
        this(new GameFactory(), dataDirectory.resolve("saves"), dataDirectory.resolve("legacy-boss.json"),
                customChapterDirectory);
    }

    GameSessionService(GameFactory factory, Path saveDirectory, Path legacyBossPath, Path customChapterDirectory) {
        this.factory = factory;
        this.saveDirectory = saveDirectory;
        this.legacyBossPath = legacyBossPath;
        this.customChapterDirectory = customChapterDirectory;
        resetEngine();
    }

    public synchronized GameSnapshot newGame(String locale) {
        resetEngine();
        game.handleInput("1");
        recordOutput();
        markCurrentRoomVisited();
        return snapshot(locale);
    }

    public synchronized GameSnapshot continueGame(String locale) {
        resetEngine();
        game.handleInput("2");
        recordOutput();
        markCurrentRoomVisited();
        return snapshot(locale);
    }

    public synchronized GameSnapshot perform(GameActionRequest request, String locale) {
        if (request == null || request.getType() == null) {
            throw new InvalidGameActionException("ACTION_TYPE_REQUIRED", "error.action.typeRequired");
        }
        validateAction(request);
        if (request.getType() == GameAction.ACK_MINI_GAME_RESULT) {
            game.acknowledgePendingMiniGameOutcome();
        } else if (request.getType() == GameAction.MINI_GAME_INPUT) {
            game.handleMiniGameInput(request.value("input"), request.objectPayload());
        } else {
            game.handleInput(toCommand(request));
        }
        recordOutput();
        markCurrentRoomVisited();
        return snapshot(locale);
    }

    public synchronized GameSnapshot snapshot(String locale) {
        game.refreshMiniGame();
        recordOutput();
        GameContext context = game.getContext();
        Room room = context.getCurrentRoom();
        List<GameSnapshot.ItemView> items = context.getPlayer().getInventory().getItems().stream()
                .map(this::itemView)
                .toList();
        return new GameSnapshot(
                context.getPhase().name(),
                normalizeLocale(locale),
                new GameSnapshot.MenuView(
                        game.getSaveService().hasSave("autosave") || game.getSaveService().latestSaveId().isPresent(),
                        context.getWorldState().getBoolean("creator_mode_unlocked")
                ),
                new GameSnapshot.RoomView(
                        room.getId(),
                        "room." + room.getId() + ".name",
                        "room." + room.getId() + ".description",
                        roomAssetKey(context, room),
                        room.getAvailableDirections().stream().map(direction -> direction.name().toLowerCase(Locale.ROOT)).sorted().toList()
                ),
                new GameSnapshot.PlayerView(
                        context.getPlayer().getName(),
                        context.getPlayer().getHealth(),
                        24,
                        context.getPlayer().getStatuses().stream().sorted().toList()
                ),
                items,
                mapView(context),
                List.copyOf(logs),
                availableActions(context),
                puzzleView(context, room),
                miniGameView(context),
                miniGameOutcomeView(context),
                battleView(context),
                context.getActiveFinalChoices().stream().map(this::choiceView).toList(),
                endingView(context),
                Map.copyOf(context.getWorldState().getFlags()),
                Map.copyOf(context.getWorldState().getCounters())
        );
    }

    public synchronized List<String> listSaves() {
        return game.getSaveService().listSaveIds();
    }

    public synchronized GameSnapshot save(String saveId, String locale) {
        output.println(game.getSaveService().save(saveId, game.getContext()));
        recordOutput();
        return snapshot(locale);
    }

    public synchronized GameSnapshot load(String saveId, String locale) {
        if (game.getContext().hasUnresolvedRoomEvent()) {
            output.println("Load blocked: finish or abandon the current room event first.");
            recordOutput();
            return snapshot(locale);
        }
        output.println(game.getSaveService().load(saveId, game.getContext()));
        recordOutput();
        markCurrentRoomVisited();
        return snapshot(locale);
    }

    public synchronized GameSnapshot deleteSave(String saveId, String locale) {
        output.println(game.getSaveService().deleteSave(saveId));
        recordOutput();
        return snapshot(locale);
    }

    private void resetEngine() {
        game = factory.createGame(() -> "", output, saveDirectory, legacyBossPath, customChapterDirectory);
        game.getContext().setPhase(GamePhase.MAIN_MENU);
        output.clear();
        logs.clear();
        visitedRoomIds.clear();
        visitedRoomIds.add(game.getContext().getWorldMap().getStartRoom().getId());
    }

    private String toCommand(GameActionRequest request) {
        return switch (request.getType()) {
            case MOVE -> "go " + requireValue(request, "direction");
            case LOOK -> "look";
            case INSPECT -> "inspect " + request.value("target");
            case ANSWER -> "answer " + requireValue(request, "answer");
            case CRAFT -> "craft " + requireValue(request, "itemId");
            case USE_ITEM -> "use " + requireValue(request, "itemId");
            case MINI_GAME_INPUT -> requireValue(request, "input");
            case ACK_MINI_GAME_RESULT -> "";
            case BATTLE_ACTION -> battleCommand(request);
            case CHOOSE_ENDING -> "choose " + requireValue(request, "choiceId");
            case BACK_TO_MENU -> "menu";
        };
    }

    private String battleCommand(GameActionRequest request) {
        String action = requireValue(request, "action").toLowerCase(Locale.ROOT);
        if ("use".equals(action)) {
            return "use " + requireValue(request, "itemId");
        }
        return action;
    }

    private void validateAction(GameActionRequest request) {
        GameContext context = game.getContext();
        GameAction action = request.getType();
        boolean allowed;
        if (context.getPhase() == GamePhase.MAIN_MENU) {
            allowed = action == GameAction.BACK_TO_MENU;
        } else if (context.hasPendingMiniGameOutcome()) {
            allowed = action == GameAction.ACK_MINI_GAME_RESULT;
        } else if (context.hasActiveMiniGame()) {
            allowed = action == GameAction.MINI_GAME_INPUT;
        } else if (context.hasActiveCustomBattle()) {
            allowed = action == GameAction.BATTLE_ACTION || action == GameAction.USE_ITEM;
        } else if (context.hasActiveCustomPuzzle()) {
            allowed = action == GameAction.ANSWER || action == GameAction.USE_ITEM;
        } else if (context.hasActiveFinalChoices()) {
            allowed = action == GameAction.CHOOSE_ENDING || action == GameAction.BACK_TO_MENU;
        } else {
            allowed = action != GameAction.MINI_GAME_INPUT
                    && action != GameAction.BATTLE_ACTION
                    && action != GameAction.CHOOSE_ENDING;
        }
        if (!allowed) {
            throw new InvalidGameActionException("ACTION_NOT_ALLOWED", "error.action.notAllowed");
        }
    }

    private String requireValue(GameActionRequest request, String key) {
        String value = request.value(key);
        if (value == null || value.isBlank()) {
            throw new InvalidGameActionException("ACTION_PAYLOAD_REQUIRED", "error.action.payloadRequired." + key);
        }
        return value;
    }

    private void recordOutput() {
        logs.addAll(output.drain());
        if (logs.size() > MAX_LOGS) {
            logs.subList(0, logs.size() - MAX_LOGS).clear();
        }
    }

    private void markCurrentRoomVisited() {
        visitedRoomIds.add(game.getContext().getCurrentRoom().getId());
    }

    private List<GameSnapshot.MapNodeView> mapView(GameContext context) {
        return context.getWorldMap().getRooms().values().stream()
                .sorted(Comparator.comparing(Room::getId))
                .map(room -> new GameSnapshot.MapNodeView(
                        room.getId(),
                        "room." + room.getId() + ".name",
                        room == context.getCurrentRoom(),
                        visitedRoomIds.contains(room.getId()),
                        room.getAvailableDirections().stream().map(Direction::name).map(String::toLowerCase).sorted().toList()
                ))
                .toList();
    }

    private GameSnapshot.ItemView itemView(String itemId) {
        Item item = itemRegistry.contains(itemId) ? itemRegistry.get(itemId) : new Item(itemId, itemId);
        return new GameSnapshot.ItemView(itemId, item.getName(), "item." + itemId, "item." + itemId);
    }

    private String roomAssetKey(GameContext context, Room room) {
        if (context.hasActiveFinalChoices()) {
            return "scene.fate_core";
        }
        if ("order_altar".equals(room.getId()) && context.getWorldState().getBoolean("altar_purified")) {
            return "scene.order_altar.purified";
        }
        if ("soul_garden".equals(room.getId()) && context.getWorldState().getBoolean("garden_restored")) {
            return "scene.soul_garden.restored";
        }
        return "scene." + room.getId();
    }

    private GameSnapshot.PuzzleView puzzleView(GameContext context, Room room) {
        String id = room.getPuzzleId();
        if (id == null || isPuzzleSolved(context, id)) {
            return null;
        }
        return switch (id) {
            case "mirror_number_door" -> new GameSnapshot.PuzzleView(id, "puzzle.mirror.prompt", List.of("18", "20", "21", "24"));
            case "rune_direction_sequence" -> new GameSnapshot.PuzzleView(id, "puzzle.rune.prompt",
                    List.of("south north east west", "north east south west", "west east north south"));
            case "soul_bell_formula" -> new GameSnapshot.PuzzleView(id, "puzzle.bell.prompt", List.of("soul_bell"));
            case "triple_seal_gate" -> new GameSnapshot.PuzzleView(id, "puzzle.seal.prompt", List.of("open"));
            default -> new GameSnapshot.PuzzleView(id, "puzzle.generic.prompt", List.of());
        };
    }

    private boolean isPuzzleSolved(GameContext context, String id) {
        return switch (id) {
            case "mirror_number_door" -> context.getWorldState().getBoolean("mirror_door_open");
            case "rune_direction_sequence" -> context.getWorldState().getBoolean("altar_gate_open");
            case "soul_bell_formula" -> context.getPlayer().getInventory().contains("soul_bell");
            case "triple_seal_gate" -> context.getWorldState().getBoolean("triple_seal_open");
            default -> context.getWorldState().getBoolean("puzzle_solved." + id);
        };
    }

    private GameSnapshot.MiniGameView miniGameView(GameContext context) {
        if (!context.hasActiveMiniGame()) {
            return null;
        }
        MiniGameViewState view = game.getActiveMiniGameViewState();
        if (view == null) {
            return null;
        }
        return new GameSnapshot.MiniGameView(
                view.id(),
                view.eventId(),
                view.difficulty(),
                view.phase(),
                view.actions(),
                view.state(),
                view.deadlineEpochMillis()
        );
    }

    private GameSnapshot.MiniGameOutcomeView miniGameOutcomeView(GameContext context) {
        if (!context.hasPendingMiniGameOutcome()) {
            return null;
        }
        GameContext.PendingMiniGameOutcome outcome = context.getPendingMiniGameOutcome();
        MiniGameResult result = outcome.result();
        return new GameSnapshot.MiniGameOutcomeView(
                outcome.miniGameId(),
                outcome.eventId(),
                outcome.difficulty(),
                result.getType().name(),
                result.getScore(),
                outcome.resolutionText(),
                result.getData()
        );
    }

    private GameSnapshot.BattleView battleView(GameContext context) {
        if (!context.hasActiveCustomBattle()) {
            return null;
        }
        CustomBattleState battle = context.getActiveCustomBattle();
        if (battle.getEnemy() == null || battle.getEnemy().getMaxHp() <= 0 || battle.getEnemyHp() <= 0) {
            return null;
        }
        return new GameSnapshot.BattleView(
                battle.getEnemy().getName(),
                battle.getEnemyHp(),
                battle.getEnemy().getMaxHp(),
                battle.getTurnNumber(),
                battle.getRolledBonus(),
                battle.isDefending(),
                List.copyOf(battle.getEnemy().getTraits()),
                battle.getLastAction()
        );
    }

    private GameSnapshot.ChoiceView choiceView(FinalChoice choice) {
        return new GameSnapshot.ChoiceView(choice.getNumber(), choice.getType().getId(),
                "choice." + choice.getType().getId());
    }

    private GameSnapshot.EndingView endingView(GameContext context) {
        for (FinalChoiceType type : FinalChoiceType.values()) {
            if (context.getWorldState().getBoolean("ending." + type.getId())) {
                return new GameSnapshot.EndingView(
                        type.getId(),
                        "ending." + type.getId() + ".title",
                        "ending." + type.getId() + ".description",
                        "ending." + type.getId()
                );
            }
        }
        return null;
    }

    private List<String> availableActions(GameContext context) {
        if (context.getPhase() == GamePhase.MAIN_MENU) {
            return List.of("NEW_GAME", "CONTINUE");
        }
        if (context.hasPendingMiniGameOutcome()) {
            return List.of("ACK_MINI_GAME_RESULT");
        }
        if (context.hasActiveMiniGame()) {
            return List.of("MINI_GAME_INPUT");
        }
        if (context.hasActiveCustomBattle()) {
            return List.of("ATTACK", "DEFEND", "ROLL", "USE_ITEM", "FLEE");
        }
        if (context.hasActiveCustomPuzzle()) {
            return List.of("ANSWER", "USE_ITEM");
        }
        if (context.hasActiveFinalChoices()) {
            return List.of("CHOOSE_ENDING", "INVENTORY", "SAVE");
        }
        return List.of("MOVE", "LOOK", "INSPECT", "ANSWER", "CRAFT", "USE_ITEM", "INVENTORY", "MAP", "CLUES", "SAVE");
    }

    private String normalizeLocale(String locale) {
        return "en-US".equalsIgnoreCase(locale) ? "en-US" : "zh-CN";
    }
}
