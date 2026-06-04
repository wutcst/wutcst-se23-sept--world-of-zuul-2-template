package zuul.minigame;

import org.junit.jupiter.api.Test;
import zuul.minigame.api.MiniGameMessage;
import zuul.minigame.api.MiniGameMessageType;
import zuul.minigame.api.MiniGameResponse;
import zuul.minigame.api.MiniGameResultType;
import zuul.minigame.api.MiniGameStartRequest;
import zuul.minigame.bridge.MiniGameBridge;
import zuul.minigame.bridge.MiniGameRegistry;
import zuul.minigame.bridge.MiniGameSessionManager;
import zuul.minigame.builtin.point.PointMiniGame;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MiniGameBridgeTest {

    @Test
    void bridgeStartsDispatchesAndRemovesFinishedSession() {
        MiniGameRegistry registry = new MiniGameRegistry();
        registry.register(new PointMiniGame());
        MiniGameSessionManager sessionManager = new MiniGameSessionManager();
        MiniGameBridge bridge = new MiniGameBridge(registry, sessionManager);

        MiniGameResponse start = bridge.startMiniGame(new MiniGameStartRequest(
                "point_game",
                "mirror_room_event",
                "normal",
                Map.of("targetPoint", 3, "maxRound", 2)
        ));
        String sessionId = start.getPayload().get("sessionId").toString();

        assertTrue(sessionManager.hasSession(sessionId));

        MiniGameResponse response = bridge.dispatch(new MiniGameMessage(
                sessionId,
                MiniGameMessageType.USER_INPUT,
                "stand",
                Map.of()
        ));

        assertTrue(response.isFinished());
        assertTrue(response.getResult().getType() == MiniGameResultType.GREAT_SUCCESS
                || response.getResult().getType() == MiniGameResultType.SUCCESS
                || response.getResult().getType() == MiniGameResultType.PARTIAL_SUCCESS
                || response.getResult().getType() == MiniGameResultType.FAILURE);
        assertFalse(sessionManager.hasSession(sessionId));
    }
}
