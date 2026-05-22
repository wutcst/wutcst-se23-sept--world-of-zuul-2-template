package zuul.ending;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import zuul.custom.LegacyBossArchive;
import zuul.core.GameContext;
import zuul.player.Player;
import zuul.state.WorldState;
import zuul.world.Room;
import zuul.world.WorldMap;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FinalChoiceResolverTest {

    @TempDir
    Path tempDir;

    @Test
    void sitOnThroneSavesLegacyBoss() {
        GameContext context = context();

        new FinalChoiceResolver(new LegacyBossArchive(tempDir.resolve("legacy-boss.json")))
                .resolve(FinalChoiceType.SIT_ON_THRONE, context);

        assertTrue(context.getWorldState().getBoolean("cycle_inherited"));
        assertTrue(context.getWorldState().getBoolean("legacy_boss_saved"));
        assertTrue(tempDir.resolve("legacy-boss.json").toFile().exists());
    }

    @Test
    void writeOwnChapterUnlocksCreatorMode() {
        GameContext context = context();

        new FinalChoiceResolver().resolve(FinalChoiceType.WRITE_OWN_CHAPTER, context);

        assertTrue(context.getWorldState().getBoolean("cycle_broken"));
        assertTrue(context.getWorldState().getBoolean("creator_mode_unlocked"));
    }

    private GameContext context() {
        Room room = new Room("test", "Test", "Test");
        return new GameContext(new Player("Tester", 20), new WorldMap(room), room, new WorldState());
    }
}
