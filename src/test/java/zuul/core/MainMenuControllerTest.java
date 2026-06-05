package zuul.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import zuul.custom.CustomChapterLoader;
import zuul.custom.CustomChapterService;
import zuul.custom.CustomChapterValidator;
import zuul.custom.CustomWorldBuilder;
import zuul.custom.LegacyBossArchive;
import zuul.ending.FinalChoiceResolver;
import zuul.event.DefaultMiniGameResultResolver;
import zuul.event.EventEngine;
import zuul.io.GameInput;
import zuul.io.GameOutput;
import zuul.item.CraftingSystem;
import zuul.minigame.bridge.MiniGameBridge;
import zuul.minigame.bridge.MiniGameRegistry;
import zuul.minigame.bridge.MiniGameSessionManager;
import zuul.player.Player;
import zuul.puzzle.PuzzleEngine;
import zuul.save.SaveService;
import zuul.state.GamePhase;
import zuul.state.WorldState;
import zuul.story.StoryTextProvider;
import zuul.world.RoomFactory;
import zuul.world.WorldMap;

import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainMenuControllerTest {

    @TempDir
    Path tempDir;

    @Test
    void newGameFromMainMenuEntersExplorePhase() {
        StoryTextProvider storyTextProvider = new StoryTextProvider();
        WorldMap worldMap = new RoomFactory(storyTextProvider).createWorld();
        GameContext context = new GameContext(new Player("Tester", 20), worldMap, worldMap.getStartRoom(), new WorldState());
        context.setPhase(GamePhase.MAIN_MENU);
        CapturingOutput output = new CapturingOutput();

        Game game = new Game(
                context,
                () -> "quit",
                output,
                new CommandParser(),
                new EventEngine(new DefaultMiniGameResultResolver()),
                new MiniGameBridge(new MiniGameRegistry(), new MiniGameSessionManager()),
                new CraftingSystem(),
                new PuzzleEngine(),
                new FinalChoiceResolver(new LegacyBossArchive(tempDir.resolve("legacy-boss.json"))),
                new CustomChapterService(
                        tempDir.resolve("custom-chapters"),
                        new CustomChapterLoader(),
                        new CustomChapterValidator(Set.of(), Set.of()),
                        new CustomWorldBuilder(),
                        new LegacyBossArchive(tempDir.resolve("legacy-boss.json"))
                ),
                storyTextProvider,
                new SaveService(tempDir.resolve("saves"))
        );

        game.handleInput("1");

        assertEquals(GamePhase.EXPLORE, context.getPhase());
        assertTrue(output.text().contains("Fate Hall"));
    }

    private static final class CapturingOutput implements GameOutput {
        private final StringBuilder text = new StringBuilder();

        @Override
        public void println(String text) {
            this.text.append(text).append('\n');
        }

        String text() {
            return text.toString();
        }
    }
}
