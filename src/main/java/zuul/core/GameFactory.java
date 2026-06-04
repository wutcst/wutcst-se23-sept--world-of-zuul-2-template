package zuul.core;

import zuul.battle.BattleSystem;
import zuul.battle.BossFactory;
import zuul.battle.DamageCalculator;
import zuul.custom.CustomChapterLoader;
import zuul.custom.CustomChapterService;
import zuul.custom.CustomChapterValidator;
import zuul.custom.CustomWorldBuilder;
import zuul.custom.LegacyBossArchive;
import zuul.event.BossDoorEvent;
import zuul.event.DefaultMiniGameResultResolver;
import zuul.event.EventEngine;
import zuul.event.MiniGameEvent;
import zuul.event.WorldFlagEvent;
import zuul.ending.EndingResolver;
import zuul.ending.FinalChoiceResolver;
import zuul.ending.FinalChoiceProvider;
import zuul.io.ConsoleInput;
import zuul.io.ConsoleOutput;
import zuul.io.GameInput;
import zuul.io.GameOutput;
import zuul.item.CraftingSystem;
import zuul.item.ItemRegistry;
import zuul.minigame.api.MiniGameContext;
import zuul.minigame.bridge.MiniGameBridge;
import zuul.minigame.bridge.MiniGameRegistry;
import zuul.minigame.bridge.MiniGameSessionManager;
import zuul.minigame.builtin.dice.DiceMiniGame;
import zuul.minigame.builtin.linkmatch.LinkMatchMiniGame;
import zuul.minigame.builtin.point.PointMiniGame;
import zuul.player.Player;
import zuul.puzzle.PuzzleEngine;
import zuul.puzzle.builtin.DirectionSequencePuzzle;
import zuul.puzzle.builtin.ItemCombinationPuzzle;
import zuul.puzzle.builtin.LogicChoicePuzzle;
import zuul.puzzle.builtin.PasswordPuzzle;
import zuul.save.SaveService;
import zuul.state.WorldState;
import zuul.story.StoryTextProvider;
import zuul.world.RoomFactory;
import zuul.world.WorldMap;

import java.util.Map;
import java.util.List;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;

public class GameFactory {

    public Game createGame() {
        return createGame(new ConsoleInput(), new ConsoleOutput());
    }

    public Game createGame(GameInput input, GameOutput output) {
        return createGame(input, output, Path.of("saves"), Path.of("legacy-boss.json"), Path.of("custom-chapters"));
    }

    public Game createGame(GameInput input, GameOutput output, Path saveDirectory,
                           Path legacyBossPath, Path customChapterDirectory) {
        MiniGameRegistry registry = new MiniGameRegistry();
        registry.register(new DiceMiniGame());
        registry.register(new PointMiniGame());
        registry.register(new LinkMatchMiniGame());
        registry.initializeAll(new MiniGameContext(output));

        MiniGameBridge miniGameBridge = new MiniGameBridge(registry, new MiniGameSessionManager());
        EventEngine eventEngine = createEventEngine(miniGameBridge);
        PuzzleEngine puzzleEngine = createPuzzleEngine();
        LegacyBossArchive legacyBossArchive = new LegacyBossArchive(legacyBossPath);
        CustomChapterService customChapterService = createCustomChapterService(registry, legacyBossArchive, customChapterDirectory);
        SaveService saveService = new SaveService(saveDirectory);
        StoryTextProvider storyTextProvider = new StoryTextProvider();

        WorldMap worldMap = new RoomFactory(storyTextProvider).createWorld();
        GameContext context = new GameContext(
                new Player("Adventurer", 24),
                worldMap,
                worldMap.getStartRoom(),
                new WorldState()
        );
        saveService.applyProfileToContext(context);

        return new Game(
                context,
                input,
                output,
                new CommandParser(),
                eventEngine,
                miniGameBridge,
                new CraftingSystem(),
                puzzleEngine,
                new FinalChoiceResolver(legacyBossArchive),
                customChapterService,
                storyTextProvider,
                saveService
        );
    }

    private CustomChapterService createCustomChapterService(MiniGameRegistry registry, LegacyBossArchive legacyBossArchive,
                                                            Path customChapterDirectory) {
        Set<String> miniGameIds = registry.getModules().stream()
                .map(module -> module.getDescriptor().getId())
                .collect(Collectors.toSet());
        Set<String> itemIds = ItemRegistry.defaults().allItems().stream()
                .map(item -> item.getId())
                .collect(Collectors.toSet());
        return new CustomChapterService(
                customChapterDirectory,
                new CustomChapterLoader(),
                new CustomChapterValidator(miniGameIds, itemIds),
                new CustomWorldBuilder(),
                legacyBossArchive
        );
    }

    private PuzzleEngine createPuzzleEngine() {
        PuzzleEngine puzzleEngine = new PuzzleEngine();
        puzzleEngine.register(new PasswordPuzzle());
        puzzleEngine.register(new DirectionSequencePuzzle());
        puzzleEngine.register(new ItemCombinationPuzzle());
        puzzleEngine.register(new LogicChoicePuzzle());
        return puzzleEngine;
    }

    private EventEngine createEventEngine(MiniGameBridge miniGameBridge) {
        EventEngine eventEngine = new EventEngine(new DefaultMiniGameResultResolver());
        eventEngine.register(new WorldFlagEvent(
                "library_clue_event",
                "You record three forbidden pages: fate begins with six; the mirror never exceeds twenty-one; failure opens another door.",
                List.of("library_note", "rune_clue"),
                List.of()
        ));
        eventEngine.register(new WorldFlagEvent(
                "broken_shelf_event",
                "Behind the broken shelf you find the true page: Zuul may be a failed self from an earlier loop. Memory Shard obtained.",
                List.of("boss_truth", "blank_dice"),
                List.of("boss_truth", "memory_shard", "boss_armor_weakened")
        ));
        eventEngine.register(new MiniGameEvent(
                "mirror_room_event",
                "point_game",
                "normal",
                Map.of("targetPoint", 21, "maxRound", 5),
                miniGameBridge
        ));
        eventEngine.register(new MiniGameEvent(
                "altar_dice_event",
                "dice_check",
                "normal",
                Map.of(),
                miniGameBridge
        ));
        eventEngine.register(new MiniGameEvent(
                "garden_link_event",
                "link_match",
                "normal",
                Map.of("size", 6, "durationSeconds", 90),
                miniGameBridge
        ));
        eventEngine.register(new WorldFlagEvent(
                "broken_mirror_event",
                "The failed reflection leaves behind silver_thread and savebreaker_key, proof that wrong answers can still become resources.",
                List.of("silver_thread", "savebreaker_key"),
                List.of("broken_fate_seen")
        ));
        eventEngine.register(new WorldFlagEvent(
                "material_storage_event",
                "You salvage broken_bell and silver_thread from old ritual crates.",
                List.of("broken_bell", "silver_thread"),
                List.of()
        ));
        eventEngine.register(new WorldFlagEvent(
                "whisper_pool_event",
                "The pool whispers the formula: a bell needs form, soul, and binding.",
                List.of("formula_note"),
                List.of()
        ));
        eventEngine.register(new BossDoorEvent(
                new BattleSystem(new BossFactory(), new DamageCalculator()),
                new EndingResolver(),
                new FinalChoiceProvider()
        ));
        return eventEngine;
    }
}
