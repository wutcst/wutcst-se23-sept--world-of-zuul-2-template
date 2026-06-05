package zuul.web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSessionServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void exposesMenuAndNormalizesLocale() {
        GameSessionService service = service();

        GameSnapshot snapshot = service.snapshot("unknown");

        assertEquals("MAIN_MENU", snapshot.phase());
        assertEquals("zh-CN", snapshot.locale());
        assertFalse(snapshot.menu().hasSave());
        assertTrue(snapshot.availableActions().contains("NEW_GAME"));
    }

    @Test
    void rejectsMissingActionType() {
        GameSessionService service = service();

        assertThrows(IllegalArgumentException.class, () -> service.perform(new GameActionRequest(), "en-US"));
        assertThrows(IllegalArgumentException.class, () -> service.perform(null, "en-US"));
    }

    @Test
    void exposesStructuredMiniGamesAndRequiresOutcomeAck() {
        GameSessionService service = service();

        GameSnapshot state = service.newGame("en-US");
        assertEquals("EXPLORE", state.phase());
        assertEquals("fate_hall", state.room().id());

        state = act(service, GameAction.MOVE, "direction", "north");
        assertEquals("memory_library", state.room().id());
        assertTrue(hasItem(state, "library_note"));

        state = act(service, GameAction.MOVE, "direction", "west");
        assertTrue(hasItem(state, "blank_dice"));
        assertTrue(state.flags().get("memory_shard"));

        act(service, GameAction.MOVE, "direction", "east");
        state = act(service, GameAction.MOVE, "direction", "south");
        state = act(service, GameAction.MOVE, "direction", "east");
        assertEquals("mirror_number_door", state.puzzle().id());

        state = act(service, GameAction.ANSWER, "answer", "21");
        assertEquals("point_game", state.miniGame().id());
        assertEquals("normal", state.miniGame().difficulty());
        assertTrue(state.miniGame().actions().contains("reroll"));
        assertTrue(state.miniGame().state().containsKey("playerDice"));
        state = act(service, GameAction.MINI_GAME_INPUT, "input", "stand");
        assertNull(state.miniGame());
        assertNotNull(state.miniGameOutcome());
        assertTrue(state.availableActions().contains("ACK_MINI_GAME_RESULT"));
        state = act(service, GameAction.ACK_MINI_GAME_RESULT, "", "");
        assertNull(state.miniGameOutcome());
        assertTrue(state.flags().get("event_completed.mirror_room_event"));
        state = act(service, GameAction.ACK_MINI_GAME_RESULT, "", "");
        assertNull(state.miniGameOutcome());
    }

    @Test
    void cancelDoesNotCompleteMiniGameEvent() {
        GameSessionService service = service();
        GameSnapshot state = service.newGame("en-US");

        act(service, GameAction.MOVE, "direction", "north");
        act(service, GameAction.MOVE, "direction", "west");
        act(service, GameAction.MOVE, "direction", "east");
        state = act(service, GameAction.MOVE, "direction", "south");
        state = act(service, GameAction.MOVE, "direction", "east");
        assertEquals("mirror_number_door", state.puzzle().id());
        state = act(service, GameAction.ANSWER, "answer", "21");
        assertEquals("point_game", state.miniGame().id());
        state = act(service, GameAction.MINI_GAME_INPUT, "input", "cancel");
        assertNull(state.miniGame());
        assertNull(state.miniGameOutcome());
        assertFalse(Boolean.TRUE.equals(state.flags().get("event_completed.mirror_room_event")));
        assertFalse(Boolean.TRUE.equals(state.flags().get("mirror_door_open")));
    }

    @Test
    void diceAndLinkMatchExposeSpecializedState() {
        GameSessionService service = service();
        GameSnapshot state = service.newGame("en-US");

        state = act(service, GameAction.MOVE, "direction", "south");
        assertEquals("rune_direction_sequence", state.puzzle().id());
        act(service, GameAction.ANSWER, "answer", "south north east west");
        state = act(service, GameAction.MOVE, "direction", "south");
        assertEquals("dice_check", state.miniGame().id());
        assertTrue(state.miniGame().actions().contains("roll"));
        state = act(service, GameAction.MINI_GAME_INPUT, "input", "roll");
        assertNull(state.miniGame());
        assertNotNull(state.miniGameOutcome());
        state = act(service, GameAction.ACK_MINI_GAME_RESULT, "", "");

        state = act(service, GameAction.MOVE, "direction", "south");
        assertEquals("link_match", state.miniGame().id());
        assertEquals(90_000L, state.miniGame().deadlineEpochMillis() - System.currentTimeMillis(), 5_000L);
        assertTrue(state.miniGame().state().containsKey("board"));
        for (int i = 0; i < 18 && state.miniGame() != null; i++) {
            state = act(service, GameAction.MINI_GAME_INPUT, "input", "match");
        }
        assertNull(state.miniGame());
        assertNotNull(state.miniGameOutcome());
        state = act(service, GameAction.ACK_MINI_GAME_RESULT, "", "");
        assertNull(state.miniGameOutcome());

        service.save("slot1", "en-US");
        assertTrue(service.listSaves().contains("slot1"));
        service.deleteSave("slot1", "en-US");
        assertFalse(service.listSaves().contains("slot1"));
    }

    @Test
    void exposesInvalidMoveLogsAndCanContinueSavedGame() {
        GameSessionService service = service();
        service.newGame("en-US");

        GameSnapshot state = act(service, GameAction.MOVE, "direction", "up");
        assertEquals("fate_hall", state.room().id());
        assertTrue(state.logs().stream().anyMatch(line -> line.contains("There is no exit")));

        service.save("autosave", "en-US");
        state = service.continueGame("en-US");
        assertEquals("fate_hall", state.room().id());
        assertTrue(state.logs().stream().anyMatch(line -> line.contains("Loaded game")));
    }

    @Test
    void coversActionCommandMappings() {
        GameSessionService service = service();
        service.newGame("en-US");

        assertNotNull(act(service, GameAction.LOOK, "", ""));
        assertNotNull(act(service, GameAction.INSPECT, "target", "map"));
        assertNotNull(act(service, GameAction.CRAFT, "itemId", "unknown"));
        assertNotNull(act(service, GameAction.USE_ITEM, "itemId", "unknown"));
        assertNotNull(act(service, GameAction.BACK_TO_MENU, "", ""));
    }

    @Test
    void rejectsActionsOutsideTheCurrentPhase() {
        GameSessionService service = service();

        InvalidGameActionException error = assertThrows(InvalidGameActionException.class,
                () -> act(service, GameAction.MOVE, "direction", "north"));

        assertEquals("ACTION_NOT_ALLOWED", error.getCode());
        assertEquals("error.action.notAllowed", error.getMessageKey());
    }

    private GameSessionService service() {
        return new GameSessionService(tempDir, tempDir.resolve("custom-chapters"));
    }

    private GameSnapshot act(GameSessionService service, GameAction type, String key, String value) {
        GameActionRequest request = new GameActionRequest();
        request.setType(type);
        request.setPayload(key.isBlank() ? Map.of() : Map.of(key, value));
        return service.perform(request, "en-US");
    }

    private boolean hasItem(GameSnapshot state, String itemId) {
        return state.inventory().stream().anyMatch(item -> item.id().equals(itemId));
    }
}
