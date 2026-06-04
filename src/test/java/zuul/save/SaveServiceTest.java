package zuul.save;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import zuul.core.GameContext;
import zuul.player.Player;
import zuul.state.WorldState;
import zuul.world.Room;
import zuul.world.WorldMap;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaveServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void savesAndLoadsPlayerAndWorldState() {
        Room start = new Room("start", "Start", "Start");
        WorldMap worldMap = new WorldMap(start);
        Player player = new Player("Tester", 20);
        WorldState worldState = new WorldState();
        GameContext context = new GameContext(player, worldMap, start, worldState);
        player.damage(5);
        player.getInventory().addItem("blank_dice");
        worldState.setBoolean("creator_mode_unlocked", true);

        SaveService saveService = new SaveService(tempDir);
        saveService.save("slot1", context);
        player.damage(10);
        player.getInventory().addItem("wrong_item");
        worldState.setBoolean("creator_mode_unlocked", false);

        String result = saveService.load("slot1", context);

        assertEquals("Loaded game: slot1", result);
        assertEquals(15, player.getHealth());
        assertTrue(player.getInventory().contains("blank_dice"));
        assertTrue(worldState.getBoolean("creator_mode_unlocked"));
    }

    @Test
    void refusesToSaveUnresolvedRoomEvent() {
        Room start = new Room("start", "Start", "Start");
        WorldMap worldMap = new WorldMap(start);
        GameContext context = new GameContext(new Player("Tester", 20), worldMap, start, new WorldState());
        context.startRoomEvent("start", "pending_event", "start");

        String result = new SaveService(tempDir).save("slot1", context);

        assertEquals("Save blocked: finish the current room event before saving.", result);
    }
}
