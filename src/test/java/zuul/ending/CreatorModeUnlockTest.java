package zuul.ending;

import org.junit.jupiter.api.Test;
import zuul.core.GameContext;
import zuul.player.Player;
import zuul.state.WorldState;
import zuul.world.Room;
import zuul.world.WorldMap;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CreatorModeUnlockTest {

    @Test
    void writeOwnChapterSetsCreatorModeFlag() {
        Room room = new Room("core", "Core", "Fate Core");
        WorldState worldState = new WorldState();
        GameContext context = new GameContext(new Player("Tester", 20), new WorldMap(room), room, worldState);

        new FinalChoiceResolver().resolve(FinalChoiceType.WRITE_OWN_CHAPTER, context);

        assertTrue(worldState.getBoolean("creator_mode_unlocked"));
    }
}
