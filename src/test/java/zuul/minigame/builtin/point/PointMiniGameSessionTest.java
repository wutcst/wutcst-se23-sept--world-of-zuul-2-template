package zuul.minigame.builtin.point;

import org.junit.jupiter.api.Test;
import zuul.minigame.api.MiniGameMessage;
import zuul.minigame.api.MiniGameMessageType;
import zuul.minigame.api.MiniGameStartRequest;

import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PointMiniGameSessionTest {

    @Test
    void hardDifficultyAllowsOneReroll() {
        PointMiniGameSession session = new PointMiniGameSession(
                new MiniGameStartRequest("point_game", "mirror_room_event", "hard", Map.of()),
                new Random(11)
        );

        assertEquals(1, session.viewState().state().get("rerollsRemaining"));

        session.handleMessage(new MiniGameMessage(session.getSessionId(), MiniGameMessageType.USER_INPUT,
                "reroll", Map.of()));

        assertEquals(0, session.viewState().state().get("rerollsRemaining"));
    }
}
