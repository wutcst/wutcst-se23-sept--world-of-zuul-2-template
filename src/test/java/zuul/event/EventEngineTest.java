package zuul.event;

import org.junit.jupiter.api.Test;
import zuul.core.GameContext;
import zuul.player.Player;
import zuul.state.WorldState;
import zuul.world.Room;
import zuul.world.WorldMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EventEngineTest {

    @Test
    void roomEventsDoNotRewardTwice() {
        Room room = new Room("test", "Test", "Test");
        room.setEventId("reward_once");
        Player player = new Player("Tester", 20);
        GameContext context = new GameContext(player, new WorldMap(room), room, new WorldState());
        EventEngine engine = new EventEngine(new DefaultMiniGameResultResolver());
        engine.register(new WorldFlagEvent("reward_once", "Reward", List.of("blank_dice"), List.of()));

        engine.triggerRoomEvent(context);
        engine.triggerRoomEvent(context);

        assertEquals(1, player.getInventory().getItems().size());
    }
}
