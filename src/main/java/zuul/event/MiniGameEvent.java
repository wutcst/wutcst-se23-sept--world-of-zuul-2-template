package zuul.event;

import zuul.core.GameContext;
import zuul.minigame.api.MiniGameResponse;
import zuul.minigame.api.MiniGameStartRequest;
import zuul.minigame.bridge.MiniGameBridge;

import java.util.Map;

public class MiniGameEvent implements GameEvent {

    private final String eventId;
    private final String miniGameId;
    private final String difficulty;
    private final Map<String, Object> parameters;
    private final MiniGameBridge miniGameBridge;

    public MiniGameEvent(String eventId, String miniGameId, String difficulty,
                         Map<String, Object> parameters, MiniGameBridge miniGameBridge) {
        this.eventId = eventId;
        this.miniGameId = miniGameId;
        this.difficulty = difficulty;
        this.parameters = Map.copyOf(parameters);
        this.miniGameBridge = miniGameBridge;
    }

    @Override
    public String getEventId() {
        return eventId;
    }

    @Override
    public EventResult trigger(GameContext context) {
        MiniGameStartRequest request = new MiniGameStartRequest(miniGameId, eventId, difficulty, parameters);
        MiniGameResponse response = miniGameBridge.startMiniGame(request);
        String sessionId = response.getPayload().get("sessionId").toString();
        context.startMiniGame(sessionId, eventId, miniGameId, difficulty);
        return EventResult.miniGameStarted(response.getText(), sessionId);
    }
}
