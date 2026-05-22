package zuul.event;

import org.junit.jupiter.api.Test;
import zuul.core.GameContext;
import zuul.minigame.api.MiniGameResult;
import zuul.minigame.api.MiniGameResultType;
import zuul.player.Player;
import zuul.state.WorldState;
import zuul.world.Room;
import zuul.world.WorldMap;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultMiniGameResultResolverTest {

    @Test
    void mirrorGreatSuccessWeakensBossAndRewardsShard() {
        Player player = new Player("Tester", 20);
        WorldState worldState = new WorldState();
        Room room = new Room("mirror", "Mirror", "Test room");
        GameContext context = new GameContext(player, new WorldMap(room), room, worldState);

        new DefaultMiniGameResultResolver().resolve(
                "mirror_room_event",
                new MiniGameResult(MiniGameResultType.GREAT_SUCCESS, 21, Map.of()),
                context
        );

        assertTrue(worldState.getBoolean("mirror_success"));
        assertTrue(worldState.getBoolean("boss_mirror_weakened"));
        assertTrue(player.getInventory().contains("mirror_shard"));
    }
}
