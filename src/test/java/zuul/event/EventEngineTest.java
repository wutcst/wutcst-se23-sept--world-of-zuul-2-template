package zuul.event;

import org.junit.jupiter.api.Test;
import zuul.core.GameContext;
import zuul.custom.CustomBattleEvent;
import zuul.custom.CustomEnemyConfig;
import zuul.player.Player;
import zuul.state.WorldState;
import zuul.world.Room;
import zuul.world.WorldMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void deferredRoomEventsRemainUnresolvedUntilCompleted() {
        Room start = new Room("start", "Start", "Start");
        Room arena = new Room("arena", "Arena", "Arena");
        arena.setEventId("arena_battle");
        WorldMap worldMap = new WorldMap(start);
        worldMap.addRoom(arena);
        Player player = new Player("Tester", 20);
        GameContext context = new GameContext(player, worldMap, arena, new WorldState());
        context.startRoomEvent("arena", "arena_battle", "start");
        EventEngine engine = new EventEngine(new DefaultMiniGameResultResolver());
        CustomEnemyConfig enemy = new CustomEnemyConfig();
        enemy.setName("Gate Warden");
        enemy.setMaxHp(12);
        enemy.setAttack(3);
        engine.register(new CustomBattleEvent("arena_battle", enemy, ""));

        engine.triggerRoomEvent(context);

        assertTrue(context.hasActiveCustomBattle());
        assertTrue(context.hasUnresolvedRoomEvent());
        assertFalse(context.getWorldState().getBoolean("event_completed.arena_battle"));

        context.clearActiveCustomBattle();
        engine.completeEvent("arena_battle", context);

        assertFalse(context.hasUnresolvedRoomEvent());
        assertTrue(context.getWorldState().getBoolean("event_completed.arena_battle"));
    }

    @Test
    void interruptedRoomEventRollsBackCheckpointAndRoom() {
        Room start = new Room("start", "Start", "Start");
        Room arena = new Room("arena", "Arena", "Arena");
        WorldMap worldMap = new WorldMap(start);
        worldMap.addRoom(arena);
        Player player = new Player("Tester", 20);
        GameContext context = new GameContext(player, worldMap, arena, new WorldState());
        context.startRoomEvent("arena", "arena_battle", "start");
        context.getPlayer().getInventory().addItem("temporary_prize");
        context.getWorldState().setBoolean("temporary_flag", true);

        context.rollbackActiveRoomEvent();

        assertEquals("start", context.getCurrentRoom().getId());
        assertFalse(context.getPlayer().getInventory().contains("temporary_prize"));
        assertFalse(context.getWorldState().getBoolean("temporary_flag"));
        assertFalse(context.hasUnresolvedRoomEvent());
    }
}
