package zuul.core;

import zuul.event.EventEngine;
import zuul.event.EventResult;
import zuul.event.EventResultType;
import zuul.ending.FinalChoice;
import zuul.ending.FinalChoiceResolver;
import zuul.ending.FinalChoiceResult;
import zuul.ending.FinalChoiceType;
import zuul.custom.CustomChapterService;
import zuul.custom.CustomBattleState;
import zuul.custom.CustomEnemyConfig;
import zuul.custom.CustomEventConfig;
import zuul.custom.CustomPuzzleState;
import zuul.io.GameInput;
import zuul.io.GameOutput;
import zuul.item.CraftingSystem;
import zuul.minigame.api.MiniGameMessage;
import zuul.minigame.api.MiniGameMessageType;
import zuul.minigame.api.MiniGameResponse;
import zuul.minigame.api.MiniGameResultType;
import zuul.minigame.api.MiniGameViewState;
import zuul.minigame.bridge.MiniGameBridge;
import zuul.puzzle.PuzzleEngine;
import zuul.puzzle.PuzzleResult;
import zuul.puzzle.PuzzleResultType;
import zuul.save.SaveService;
import zuul.state.GamePhase;
import zuul.story.StoryBeat;
import zuul.story.StoryTextProvider;
import zuul.world.Direction;
import zuul.world.Room;
import zuul.world.RoomFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class Game {

    private final GameContext context;
    private final GameInput input;
    private final GameOutput output;
    private final CommandParser commandParser;
    private final EventEngine eventEngine;
    private final MiniGameBridge miniGameBridge;
    private final CraftingSystem craftingSystem;
    private final PuzzleEngine puzzleEngine;
    private final FinalChoiceResolver finalChoiceResolver;
    private final CustomChapterService customChapterService;
    private final StoryTextProvider storyTextProvider;
    private final SaveService saveService;
    private boolean over;

    public Game(GameContext context, GameInput input, GameOutput output, CommandParser commandParser,
                EventEngine eventEngine, MiniGameBridge miniGameBridge, CraftingSystem craftingSystem,
                PuzzleEngine puzzleEngine, FinalChoiceResolver finalChoiceResolver,
                CustomChapterService customChapterService, StoryTextProvider storyTextProvider,
                SaveService saveService) {
        this.context = context;
        this.input = input;
        this.output = output;
        this.commandParser = commandParser;
        this.eventEngine = eventEngine;
        this.miniGameBridge = miniGameBridge;
        this.craftingSystem = craftingSystem;
        this.puzzleEngine = puzzleEngine;
        this.finalChoiceResolver = finalChoiceResolver;
        this.customChapterService = customChapterService;
        this.storyTextProvider = storyTextProvider;
        this.saveService = saveService;
    }

    public void start() {
        output.println("World of Zuul: Uncertain Fate");
        context.setPhase(GamePhase.MAIN_MENU);
        output.println(mainMenuText());
        new GameLoop(input, this).run();
    }

    public void handleInput(String line) {
        if (context.getPhase() == GamePhase.MAIN_MENU) {
            handleMenuInput(line);
        } else if (context.hasActiveMiniGame()) {
            handleMiniGameInput(line, Map.of());
        } else if (context.hasActiveCustomBattle()) {
            handleCustomBattleCommand(commandParser.parse(line));
        } else if (context.hasPendingMiniGameOutcome()) {
            handlePendingMiniGameOutcome(commandParser.parse(line));
        } else {
            Command command = commandParser.parse(line);
            if (context.getPhase() == GamePhase.LEGACY_BOSS_ARCHIVE
                    && !"archive".equals(command.getVerb())
                    && !"back".equals(command.getVerb())
                    && !"menu".equals(command.getVerb())
                    && !"quit".equals(command.getVerb())) {
                archive(command.getVerb() + (command.getArgument().isBlank() ? "" : " " + command.getArgument()));
            } else {
                handleCommand(command);
            }
        }
    }

    public void handleCommand(Command command) {
        switch (command.getVerb()) {
            case "go" -> move(command.getArgument());
            case "look" -> output.println(describeCurrentRoom());
            case "inspect", "read" -> inspect(command.getArgument());
            case "answer" -> answer(command.getArgument());
            case "skip" -> skipCustomPuzzle();
            case "attack", "defend", "roll", "flee" -> {
                if (context.hasActiveCustomBattle()) {
                    handleCustomBattleCommand(command);
                } else {
                    output.println("There is no active battle.");
                }
            }
            case "use" -> use(command.getArgument());
            case "clues" -> output.println(cluesText());
            case "flags" -> output.println(flagsText());
            case "choices" -> output.println(choicesText());
            case "choose" -> choose(command.getArgument());
            case "custom" -> custom(command.getArgument());
            case "archive" -> archive(command.getArgument());
            case "back", "menu" -> back();
            case "save" -> output.println(saveService.save(command.getArgument(), context));
            case "load" -> load(command.getArgument());
            case "saves" -> output.println(saveService.listSaves());
            case "delete" -> delete(command.getArgument());
            case "reset" -> output.println(saveService.resetSaves());
            case "inventory" -> output.println(context.getPlayer().getInventory().describe());
            case "status" -> output.println(context.getPlayer().describeStatus());
            case "craft" -> craft(command.getArgument());
            case "help" -> output.println(helpText());
            case "quit" -> {
                rollbackInterruptedRoomEvent();
                over = true;
                output.println("You step away from Zuul, for now.");
            }
            default -> output.println("I do not understand that command. Type 'help' for options.");
        }
    }

    private String mainMenuText() {
        boolean hasSave = saveService.hasSave("autosave") || saveService.latestSaveId().isPresent();
        boolean creatorUnlocked = saveService.loadProfile().isCreatorModeUnlocked()
                || context.getWorldState().getBoolean("creator_mode_unlocked");
        return """
                Main Menu
                1. New Game
                2. Continue %s
                3. Custom Chapter %s
                4. Legacy Boss Archive
                5. Quit
                """.formatted(hasSave ? "" : "(no save)", creatorUnlocked ? "" : "(locked)");
    }

    private void handleMenuInput(String line) {
        String choice = line == null ? "" : line.trim().toLowerCase();
        if (choice.startsWith("1")) {
            choice = "1";
        } else if (choice.startsWith("2")) {
            choice = "2";
        } else if (choice.startsWith("3")) {
            choice = "3";
        } else if (choice.startsWith("4")) {
            choice = "4";
        } else if (choice.startsWith("5")) {
            choice = "5";
        }
        switch (choice) {
            case "1", "new", "new game" -> newGame();
            case "2", "continue" -> continueGame();
            case "3", "custom", "custom chapter" -> {
                if (!saveService.loadProfile().isCreatorModeUnlocked()
                        && !context.getWorldState().getBoolean("creator_mode_unlocked")) {
                    output.println("Custom Chapter is locked. Break the loop with `write_own_chapter` first.");
                    output.println(mainMenuText());
                    return;
                }
                context.setPhase(GamePhase.EXPLORE);
                output.println(customChapterService.listChapters());
                output.println("Use `custom play <chapter_id>` to begin, or `menu` to return.");
            }
            case "4", "archive", "legacy boss archive" -> {
                context.setPhase(GamePhase.LEGACY_BOSS_ARCHIVE);
                output.println("Legacy Boss Archive");
                output.println(customChapterService.getLegacyBossArchive().listArchivedBosses());
                output.println("Commands: archive list, archive info <boss_id>, archive select <boss_id...>, archive delete <boss_id>, back.");
            }
            case "5", "quit", "exit" -> {
                over = true;
                output.println("You step away from Zuul, for now.");
            }
            default -> output.println(mainMenuText());
        }
    }

    private void newGame() {
        WorldMapFresh fresh = createFreshWorld();
        context.reset(new zuul.player.Player("Adventurer", 24), fresh.worldMap(), fresh.worldMap().getStartRoom(), new zuul.state.WorldState());
        saveService.applyProfileToContext(context);
        output.println(storyTextProvider.get(StoryBeat.INTRO));
        output.println("Type 'help' for commands. Type 'look' to inspect the room.");
        output.println(describeCurrentRoom());
    }

    private void continueGame() {
        String saveId = saveService.hasSave("autosave") ? "autosave" : saveService.latestSaveId().orElse("");
        if (saveId.isBlank()) {
            output.println("No save is available yet.");
            output.println(mainMenuText());
            return;
        }
        output.println(saveService.load(saveId, context));
        output.println(describeCurrentRoom());
    }

    private WorldMapFresh createFreshWorld() {
        return new WorldMapFresh(new RoomFactory(storyTextProvider).createWorld());
    }

    private record WorldMapFresh(zuul.world.WorldMap worldMap) {}

    private void move(String directionText) {
        Direction direction = Direction.fromText(directionText).orElse(null);
        if (direction == null) {
            output.println("Choose a direction: north, south, east, west, up, or down.");
            return;
        }

        if (!canMove(direction)) {
            return;
        }

        Room nextRoom = context.getCurrentRoom().getExit(direction);
        if (nextRoom == null) {
            output.println("There is no exit that way.");
            return;
        }

        Room previousRoom = context.getCurrentRoom();
        context.setCurrentRoom(nextRoom);
        output.println(describeCurrentRoom());
        String eventId = nextRoom.getEventId();
        if (eventId != null && !context.getWorldState().getBoolean("event_completed." + eventId)) {
            context.startRoomEvent(nextRoom.getId(), eventId, previousRoom.getId());
        }
        try {
            EventResult result = eventEngine.triggerRoomEvent(context);
            printEventResult(result);
        } catch (RuntimeException ex) {
            context.rollbackActiveRoomEvent();
            output.println("Room event failed and progress was rolled back: " + ex.getMessage());
        }
    }

    private boolean canMove(Direction direction) {
        if (context.hasUnresolvedRoomEvent()) {
            output.println("Finish the current room event before leaving.");
            return false;
        }
        String roomId = context.getCurrentRoom().getId();
        if ("rune_floor".equals(roomId) && direction == Direction.SOUTH
                && !context.getWorldState().getBoolean("altar_gate_open")) {
            output.println("The rune floor blocks the altar path. Try solving the direction sequence first.");
            return false;
        }
        if ("triple_seal_gate".equals(roomId) && direction == Direction.SOUTH
                && !context.getWorldState().getBoolean("triple_seal_open")) {
            output.println("The three seals hold firm. Try `answer open` when you have enough proof.");
            return false;
        }
        return true;
    }

    public void handleMiniGameInput(String inputLine, Map<String, Object> payload) {
        MiniGameMessage message = new MiniGameMessage(
                context.getActiveMiniGameSessionId(),
                MiniGameMessageType.USER_INPUT,
                inputLine,
                payload == null ? Map.of() : payload
        );
        MiniGameResponse response = miniGameBridge.dispatch(message);
        output.println(response.getText());
        if (response.isFinished()) {
            applyFinishedMiniGame(response);
        }
    }

    public void refreshMiniGame() {
        if (!context.hasActiveMiniGame()) {
            return;
        }
        MiniGameResponse response = miniGameBridge.refresh(context.getActiveMiniGameSessionId());
        if (response != null && response.isFinished()) {
            output.println(response.getText());
            applyFinishedMiniGame(response);
        }
    }

    private void applyFinishedMiniGame(MiniGameResponse response) {
        String eventId = context.getActiveEventId();
        String miniGameId = context.getActiveMiniGameId();
        String difficulty = context.getActiveMiniGameDifficulty();
        context.clearActiveMiniGame();
        if (response.getResult() == null || response.getResult().getType() == MiniGameResultType.CANCELLED) {
            rollbackInterruptedRoomEvent();
            return;
        }
        String resolutionText = eventEngine.applyMiniGameResult(eventId, response.getResult(), context);
        context.setPendingMiniGameOutcome(miniGameId, eventId, difficulty, response.getResult(), resolutionText);
        output.println(resolutionText);
    }

    public void acknowledgePendingMiniGameOutcome() {
        if (!context.hasPendingMiniGameOutcome()) {
            return;
        }
        GameContext.PendingMiniGameOutcome outcome = context.getPendingMiniGameOutcome();
        eventEngine.completeEvent(outcome.eventId(), context);
        context.clearPendingMiniGameOutcome();
    }

    private void handlePendingMiniGameOutcome(Command command) {
        switch (command.getVerb()) {
            case "ack", "confirm", "continue" -> {
                acknowledgePendingMiniGameOutcome();
                output.println("Event complete.");
            }
            case "status" -> output.println(context.getPlayer().describeStatus());
            case "inventory" -> output.println(context.getPlayer().getInventory().describe());
            case "quit" -> {
                rollbackInterruptedRoomEvent();
                over = true;
                output.println("You step away from Zuul, for now.");
            }
            default -> output.println("Confirm the event result before leaving: type `confirm`.");
        }
    }

    public MiniGameViewState getActiveMiniGameViewState() {
        if (!context.hasActiveMiniGame()) {
            return null;
        }
        return miniGameBridge.viewState(context.getActiveMiniGameSessionId());
    }

    private void craft(String argument) {
        if (!"soul_bell".equalsIgnoreCase(argument)) {
            output.println("Known recipe: craft soul_bell.");
            return;
        }
        String missing = craftingSystem.missingSoulBellCategory(context.getPlayer().getInventory());
        if (missing == null && craftingSystem.craftSoulBell(context.getPlayer().getInventory())) {
            output.println("You craft the soul_bell.");
        } else {
            output.println("The formula is incomplete. You are still missing: " + missing + ".");
        }
    }

    private void inspect(String argument) {
        if (context.getCurrentRoom().getPuzzleId() != null) {
            PuzzleResult result = puzzleEngine.inspectCurrentPuzzle(context);
            output.println(result.getMessage());
            return;
        }

        output.println(scenicInspectText(argument));
    }

    private void answer(String argument) {
        if (argument == null || argument.isBlank()) {
            output.println("Answer with something specific, such as `answer 21` or `answer open`.");
            return;
        }

        if (context.hasActiveCustomPuzzle()) {
            answerCustomPuzzle(argument);
            return;
        }

        GameContext.EventCheckpoint checkpoint = context.captureEventCheckpoint();
        PuzzleResult result = puzzleEngine.attemptCurrentPuzzle(argument, context);
        output.println(result.getMessage());
        if (result.getType() == PuzzleResultType.SOLVED && context.getCurrentRoom().getPuzzleId() != null) {
            context.getWorldState().setBoolean("puzzle_solved." + context.getCurrentRoom().getPuzzleId(), true);
        }
        Object startEventId = result.getData().get("startEventId");
        if (startEventId instanceof String eventId) {
            context.startRoomEvent(context.getCurrentRoom().getId(), eventId, context.getCurrentRoom().getId(), checkpoint);
            printEventResult(eventEngine.trigger(eventId, context));
        }
    }

    private void use(String argument) {
        if (context.hasActiveCustomBattle()) {
            handleCustomBattleCommand(new Command("use", argument));
            return;
        }
        if (argument == null || argument.isBlank()) {
            output.println("Use what? Try `use soul_bell` after crafting it.");
            return;
        }
        if ("soul_bell".equalsIgnoreCase(argument) && context.getPlayer().getInventory().contains("soul_bell")) {
            context.getWorldState().setBoolean("soul_bell_readied", true);
            output.println("You ready the soul_bell. Its sound will dampen Zuul's rage in the final battle.");
            return;
        }
        output.println("That item cannot be used here.");
    }

    private String scenicInspectText(String argument) {
        return switch (context.getCurrentRoom().getId()) {
            case "memory_library" -> "The forbidden book records three pages. Use `clues` to review them.";
            case "broken_shelf" -> "The broken shelf has already given up its true page.";
            case "material_storage" -> "The crates smell of metal, thread, and old ritual smoke.";
            case "whisper_pool" -> "The water repeats: form, soul, binding.";
            case "zuul_throne" -> "The corrupted fate core turns behind the throne like a silent die.";
            default -> "You inspect the room, but find no new clue.";
        };
    }

    private String describeCurrentRoom() {
        String puzzleId = context.getCurrentRoom().getPuzzleId();
        boolean solved = puzzleId != null && context.getWorldState().getBoolean("puzzle_solved." + puzzleId);
        if ("mirror_number_door".equals(puzzleId)) {
            solved = context.getWorldState().getBoolean("mirror_door_open");
        } else if ("rune_direction_sequence".equals(puzzleId)) {
            solved = context.getWorldState().getBoolean("altar_gate_open");
        } else if ("soul_bell_formula".equals(puzzleId)) {
            solved = context.getPlayer().getInventory().contains("soul_bell");
        } else if ("triple_seal_gate".equals(puzzleId)) {
            solved = context.getWorldState().getBoolean("triple_seal_open");
        }
        return context.getCurrentRoom().describe(solved);
    }

    private String cluesText() {
        StringBuilder builder = new StringBuilder("Current clues:");
        if (context.getPlayer().getInventory().contains("library_note")) {
            builder.append("\n1. Fate begins with six.");
            builder.append("\n2. The mirror never accepts more than twenty-one.");
            builder.append("\n3. Failure opens another door.");
        }
        if (context.getPlayer().getInventory().contains("rune_clue")) {
            builder.append("\n4. Rune order follows the six-sided die: south, north, east, west.");
        }
        if (context.getPlayer().getInventory().contains("formula_note")) {
            builder.append("\n5. A bell needs form, soul, and binding.");
        }
        if (context.getPlayer().getInventory().contains("boss_truth")) {
            builder.append("\n6. The Zuul Overlord may be a failed self from a previous loop.");
        }
        if ("Current clues:".contentEquals(builder)) {
            builder.append("\nNo clues recorded yet. Try reading and inspecting key rooms.");
        }
        return builder.toString();
    }

    private String flagsText() {
        return "Important flags:"
                + "\nmemory_shard=" + context.getWorldState().getBoolean("memory_shard")
                + "\norder_shard=" + context.getWorldState().getBoolean("order_shard")
                + "\nsoul_shard=" + context.getWorldState().getBoolean("soul_shard")
                + "\naltar_purified=" + context.getWorldState().getBoolean("altar_purified")
                + "\naltar_corrupted=" + context.getWorldState().getBoolean("altar_corrupted")
                + "\ntriple_seal_open=" + context.getWorldState().getBoolean("triple_seal_open");
    }

    private String choicesText() {
        if (!context.hasActiveFinalChoices()) {
            return "No final choices are available yet.";
        }
        StringBuilder builder = new StringBuilder("""
                """).append(storyTextProvider.get(StoryBeat.FINAL_CHOICE)).append("""
                Your available final choices:
                """);
        for (FinalChoice choice : context.getActiveFinalChoices()) {
            builder.append(choice.describe()).append("\n");
        }
        builder.append("Use `choose <number>` or `choose <choice_id>`.");
        return builder.toString();
    }

    private void choose(String argument) {
        if (!context.hasActiveFinalChoices()) {
            output.println("There is no final choice to make yet.");
            return;
        }
        if (argument == null || argument.isBlank()) {
            output.println("Choose one option by number or id. Type `choices` to review them.");
            return;
        }

        FinalChoice selected = findFinalChoice(argument.trim());
        if (selected == null) {
            output.println("That final choice is not available. Type `choices` to review your options.");
            return;
        }

        FinalChoiceResult result = finalChoiceResolver.resolve(selected.getType(), context);
        context.getWorldState().setBoolean("ending." + selected.getType().getId(), true);
        context.clearActiveFinalChoices();
        output.println(result.getText());
        saveService.saveProfileFromContext(context);
        if (context.getWorldState().getBoolean("creator_mode_unlocked")) {
            output.println(saveService.save("autosave", context));
        }
        if (result.isGameCompleted()) {
            over = true;
        }
        if (context.getActiveRoomEventId() != null) {
            eventEngine.completeEvent(context.getActiveRoomEventId(), context);
        }
    }

    private FinalChoice findFinalChoice(String input) {
        try {
            int number = Integer.parseInt(input);
            for (FinalChoice choice : context.getActiveFinalChoices()) {
                if (choice.getNumber() == number) {
                    return choice;
                }
            }
            return null;
        } catch (NumberFormatException ignored) {
            // Fall through to id lookup.
        }

        FinalChoiceType requested;
        try {
            requested = FinalChoiceType.fromId(input);
        } catch (IllegalArgumentException ex) {
            return null;
        }
        for (FinalChoice choice : context.getActiveFinalChoices()) {
            if (choice.getType() == requested) {
                return choice;
            }
        }
        return null;
    }

    private void custom(String argument) {
        String trimmed = argument == null ? "" : argument.trim();
        if (trimmed.isEmpty()) {
            output.println("Custom commands: custom list, custom info <id>, custom validate <id>, custom play <id>.");
            return;
        }

        String[] parts = trimmed.split("\\s+", 2);
        String action = parts[0].toLowerCase();
        String chapterId = parts.length > 1 ? parts[1].trim() : "";

        switch (action) {
            case "list" -> output.println(customChapterService.listChapters());
            case "info" -> output.println(chapterId.isBlank()
                    ? "Usage: custom info <chapter_id>"
                    : customChapterService.info(chapterId));
            case "validate" -> output.println(chapterId.isBlank()
                    ? "Usage: custom validate <chapter_id>"
                    : customChapterService.validate(chapterId));
            case "play" -> {
                if (!context.getWorldState().getBoolean("creator_mode_unlocked")) {
                    output.println("Creator Mode is locked. Unlock it by choosing `write_own_chapter` after collecting all anti-cycle key items.");
                    return;
                }
                output.println(chapterId.isBlank()
                        ? "Usage: custom play <chapter_id>"
                        : customChapterService.play(chapterId, context, eventEngine, miniGameBridge));
            }
            default -> output.println("Unknown custom command. Try custom list, info, validate, or play.");
        }
    }

    private void archive(String argument) {
        String trimmed = argument == null ? "" : argument.trim();
        if (trimmed.isBlank()) {
            output.println("Archive commands: archive list, archive info <boss_id>, archive select <boss_id...>, archive delete <boss_id>, archive back.");
            return;
        }
        String[] parts = trimmed.split("\\s+", 2);
        String action = parts[0].toLowerCase();
        String rest = parts.length > 1 ? parts[1].trim() : "";
        switch (action) {
            case "list" -> output.println(customChapterService.getLegacyBossArchive().listArchivedBosses());
            case "info" -> output.println(rest.isBlank()
                    ? "Usage: archive info <boss_id>"
                    : customChapterService.getLegacyBossArchive().describeArchivedBoss(rest));
            case "delete" -> output.println(rest.isBlank()
                    ? "Usage: archive delete <boss_id>"
                    : customChapterService.getLegacyBossArchive().deleteArchivedBoss(rest));
            case "select" -> selectArchivedBosses(rest);
            case "back" -> back();
            default -> output.println("Unknown archive command.");
        }
    }

    private void delete(String argument) {
        String trimmed = argument == null ? "" : argument.trim();
        if (trimmed.toLowerCase().startsWith("save ")) {
            output.println(saveService.deleteSave(trimmed.substring(5).trim()));
            return;
        }
        output.println("Usage: delete save <id>");
    }

    private void selectArchivedBosses(String bossIdsText) {
        if (bossIdsText == null || bossIdsText.isBlank()) {
            output.println("Usage: archive select <boss_id> [boss_id...]");
            return;
        }
        String[] ids = bossIdsText.trim().split("\\s+");
        List<CustomEnemyConfig> enemies = new ArrayList<>();
        for (String id : ids) {
            customChapterService.getLegacyBossArchive().loadArchivedEnemy(id).ifPresent(enemies::add);
        }
        if (enemies.isEmpty()) {
            output.println("No selected bosses could be loaded.");
            return;
        }
        CustomEnemyConfig first = enemies.remove(0);
        CustomBattleState state = new CustomBattleState("archive." + first.getEnemyId(), first, "", List.of(), List.of());
        state.getGauntletQueue().addAll(enemies);
        context.startCustomBattle(state);
        output.println("Archive battle started: " + first.getName());
        if (!enemies.isEmpty()) {
            output.println("Gauntlet queued bosses: " + enemies.size());
        }
        output.println("Commands: attack, defend, roll, use <item>, status, flee.");
    }

    private void back() {
        rollbackInterruptedRoomEvent();
        context.setPhase(GamePhase.MAIN_MENU);
        output.println(mainMenuText());
    }

    private void load(String saveId) {
        if (context.hasUnresolvedRoomEvent()) {
            output.println("Load blocked: finish or abandon the current room event first.");
            return;
        }
        output.println(saveService.load(saveId, context));
    }

    private void answerCustomPuzzle(String argument) {
        CustomPuzzleState state = context.getActiveCustomPuzzle();
        CustomEventConfig puzzle = state.getPuzzle();
        String puzzleId = puzzle.getId() == null || puzzle.getId().isBlank() ? state.getEventId() : puzzle.getId();
        String normalized = Boolean.TRUE.equals(puzzle.getCaseSensitive()) ? argument.trim() : argument.trim().toLowerCase();
        List<String> answers = new ArrayList<>();
        if (puzzle.getAnswer() != null && !puzzle.getAnswer().isBlank()) {
            answers.add(puzzle.getAnswer());
        }
        if (puzzle.getAnswers() != null) {
            answers.addAll(puzzle.getAnswers());
        }
        boolean solved = answers.stream()
                .filter(answer -> answer != null && !answer.isBlank())
                .map(answer -> Boolean.TRUE.equals(puzzle.getCaseSensitive()) ? answer.trim() : answer.trim().toLowerCase())
                .anyMatch(answer -> answer.equals(normalized));
        if (solved) {
            context.getWorldState().setBoolean("custom.puzzle.solved." + puzzleId, true);
            context.clearActiveCustomPuzzle();
            String followUp = customChapterService.getEventExecutor().execute(puzzle.getOnSolved(), context);
            eventEngine.completeEvent(state.getEventId(), context);
            output.println("Puzzle solved." + (followUp.isBlank() ? "" : "\n" + followUp));
            saveService.save("autosave", context);
            return;
        }
        int attempts = state.incrementAttempts();
        Integer maxAttempts = puzzle.getMaxAttempts();
        if (maxAttempts != null && attempts >= maxAttempts) {
            context.clearActiveCustomPuzzle();
            String followUp = customChapterService.getEventExecutor().execute(puzzle.getOnFailed(), context);
            eventEngine.completeEvent(state.getEventId(), context);
            output.println("Puzzle failed." + (followUp.isBlank() ? "" : "\n" + followUp));
            return;
        }
        output.println("The puzzle refuses that answer. Attempts: " + attempts + (maxAttempts == null ? "" : "/" + maxAttempts));
    }

    private void skipCustomPuzzle() {
        if (!context.hasActiveCustomPuzzle()) {
            output.println("There is no custom puzzle to skip.");
            return;
        }
        CustomPuzzleState state = context.getActiveCustomPuzzle();
        if (!Boolean.TRUE.equals(state.getPuzzle().getSkippable())) {
            output.println("This puzzle cannot be skipped.");
            return;
        }
        String followUp = customChapterService.getEventExecutor().execute(state.getPuzzle().getOnFailed(), context);
        context.clearActiveCustomPuzzle();
        eventEngine.completeEvent(state.getEventId(), context);
        output.println("Puzzle skipped." + (followUp.isBlank() ? "" : "\n" + followUp));
    }

    private void handleCustomBattleCommand(Command command) {
        if (!context.hasActiveCustomBattle()) {
            output.println("There is no active battle.");
            return;
        }
        CustomBattleState battle = context.getActiveCustomBattle();
        switch (command.getVerb()) {
            case "attack" -> customBattleAttack(battle);
            case "defend" -> {
                battle.setDefending(true);
                battle.setLastAction("defend");
                output.println("You brace against the next blow.");
                customBossAction(battle);
            }
            case "roll" -> {
                int roll = ThreadLocalRandom.current().nextInt(1, 7);
                battle.setRolledBonus(Math.max(0, roll - 3));
                battle.setLastAction("roll");
                output.println("You roll " + roll + ". Attack bonus for this turn: +" + battle.getRolledBonus() + ".");
            }
            case "use" -> customBattleUse(command.getArgument(), battle);
            case "status" -> output.println(customBattleStatus(battle));
            case "inventory" -> output.println(context.getPlayer().getInventory().describe());
            case "save" -> output.println(saveService.save(command.getArgument(), context));
            case "flee" -> {
                rollbackInterruptedRoomEvent();
                output.println("You flee the custom battle.");
            }
            case "help" -> output.println("Battle commands: attack, defend, roll, use <item>, status, flee.");
            case "quit" -> {
                rollbackInterruptedRoomEvent();
                over = true;
                output.println("You step away from Zuul, for now.");
            }
            default -> output.println("Battle commands: attack, defend, roll, use <item>, status, flee.");
        }
    }

    private void customBattleAttack(CustomBattleState battle) {
        int damage = 6 + battle.getRolledBonus();
        if (context.getPlayer().getInventory().contains("throne_fragment")) {
            damage += 3;
        }
        if (battle.getEnemy().getWeaknesses().stream().anyMatch(context.getPlayer().getInventory()::contains)) {
            damage += 5;
        }
        if ("attack".equals(battle.getLastAction()) && battle.getEnemy().getTraits().contains("memory_eater")) {
            damage = Math.max(1, damage / 2);
        }
        if (battle.getEnemy().getTraits().contains("soul_armor") && !context.getPlayer().getInventory().contains("soul_bell")) {
            damage = Math.max(1, damage - 4);
        }
        damage = Math.max(1, damage - battle.getEnemy().getDefense());
        battle.damageEnemy(damage);
        battle.setLastAction("attack");
        String text = "You strike " + battle.getEnemy().getName() + " for " + damage + " damage.";
        if (battle.getEnemy().getTraits().contains("reflective") && battle.getTurnNumber() % 3 == 0) {
            context.getPlayer().damage(2);
            text += " Reflective trait returns 2 damage.";
        }
        output.println(text);
        if (!checkCustomBattleEnd(battle)) {
            customBossAction(battle);
        }
    }

    private void customBattleUse(String itemId, CustomBattleState battle) {
        if (itemId == null || itemId.isBlank()) {
            output.println("Use what?");
            return;
        }
        if (!context.getPlayer().getInventory().contains(itemId)) {
            output.println("You do not have: " + itemId + ".");
            return;
        }
        String text;
        switch (itemId) {
            case "soul_bell" -> {
                battle.damageEnemy(5);
                text = "The soul_bell cracks the boss armor for 5 damage.";
            }
            case "blank_dice" -> {
                battle.setRolledBonus(3);
                text = "The blank_dice cancels fate. Your next attack gains +3.";
            }
            case "pure_seed" -> {
                context.getPlayer().heal(6);
                text = "The pure_seed restores 6 HP.";
            }
            case "savebreaker_key" -> {
                battle.damageEnemy(8);
                text = "The savebreaker_key interrupts the loop for 8 damage.";
            }
            default -> {
                battle.damageEnemy(2);
                text = "You force " + itemId + " into the story for 2 damage.";
            }
        }
        battle.setLastAction("use:" + itemId);
        output.println(text);
        if (!checkCustomBattleEnd(battle)) {
            customBossAction(battle);
        }
    }

    private void customBossAction(CustomBattleState battle) {
        int incoming = Math.max(1, battle.getEnemy().getAttack() + battle.getEnemy().getDiceBonus() - (battle.isDefending() ? 4 : 0));
        if (battle.getEnemy().getTraits().contains("dice_bound")) {
            incoming += ThreadLocalRandom.current().nextInt(0, 4);
        }
        context.getPlayer().damage(incoming);
        output.println(battle.getEnemy().getName() + " hits you for " + incoming + " damage.");
        if (!checkCustomBattleEnd(battle)) {
            battle.nextTurn();
        }
    }

    private boolean checkCustomBattleEnd(CustomBattleState battle) {
        if (battle.getEnemyHp() <= 0) {
            context.getPlayer().heal(4);
            if (battle.startNextGauntletBattle()) {
                output.println("Boss defeated. You recover 4 HP. Next gauntlet boss: " + battle.getEnemy().getName() + ".");
                return true;
            }
            if (battle.getRewardItemId() != null && !battle.getRewardItemId().isBlank()) {
                context.getPlayer().getInventory().addItem(battle.getRewardItemId());
            }
            for (String reward : battle.getEnemy().getRewards()) {
                context.getPlayer().getInventory().addItem(reward);
            }
            customChapterService.getLegacyBossArchive().archiveEnemy(battle.getEnemy(), "custom_battle");
            String followUp = customChapterService.getEventExecutor().execute(battle.getOnWin(), context);
            context.clearActiveCustomBattle();
            eventEngine.completeEvent(battle.getEventId(), context);
            output.println("Battle won." + (followUp.isBlank() ? "" : "\n" + followUp));
            saveService.save("autosave", context);
            return true;
        }
        if (!context.getPlayer().isAlive()) {
            String followUp = customChapterService.getEventExecutor().execute(battle.getOnLose(), context);
            context.clearActiveCustomBattle();
            eventEngine.completeEvent(battle.getEventId(), context);
            output.println("Battle lost." + (followUp.isBlank() ? "" : "\n" + followUp));
            over = true;
            return true;
        }
        return false;
    }

    private String customBattleStatus(CustomBattleState battle) {
        return "Battle status:"
                + "\nPlayer HP: " + context.getPlayer().getHealth()
                + "\nBoss: " + battle.getEnemy().getName()
                + "\nBoss HP: " + battle.getEnemyHp() + "/" + battle.getEnemy().getMaxHp()
                + "\nTurn: " + battle.getTurnNumber()
                + "\nTraits: " + (battle.getEnemy().getTraits().isEmpty() ? "none" : String.join(", ", battle.getEnemy().getTraits()));
    }

    private void printEventResult(EventResult result) {
        if (result.getType() != EventResultType.NONE) {
            output.println(result.getText());
        }
        if (result.getType() == EventResultType.GAME_COMPLETED) {
            over = true;
        }
    }

    private void rollbackInterruptedRoomEvent() {
        if (context.hasUnresolvedRoomEvent()) {
            context.rollbackActiveRoomEvent();
            output.println("Current room event interrupted. Progress was rolled back.");
        }
    }

    private String helpText() {
        if (context.hasActiveMiniGame()) {
            return "Mini-game commands: type the requested mini-game input, or try cancel if supported.";
        }
        if (context.hasActiveCustomBattle()) {
            return "Battle commands: attack, defend, roll, use <item>, status, flee.";
        }
        if (context.hasActiveCustomPuzzle()) {
            return "Puzzle commands: answer <content>, status, inventory, save, quit.";
        }
        if (context.hasActiveFinalChoices()) {
            return "Final choice commands: choices, choose <number|choice_id>, inventory, flags, save, quit.";
        }
        return """
                Commands:
                go north/south/east/west/up/down
                look
                inspect
                read
                answer <content>
                use <item>
                inventory / bag
                status
                clues
                flags
                choices
                choose <number|choice_id>
                custom list/info/validate/play
                save <id>
                load <id>
                saves
                reset
                craft soul_bell
                quit
                During mini games, type the requested mini-game input directly.
                """;
    }

    public boolean isOver() {
        return over;
    }

    public GameContext getContext() {
        return context;
    }

    public SaveService getSaveService() {
        return saveService;
    }
}
