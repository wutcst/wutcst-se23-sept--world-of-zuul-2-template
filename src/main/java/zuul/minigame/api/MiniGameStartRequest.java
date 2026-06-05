package zuul.minigame.api;

import java.util.Map;

public class MiniGameStartRequest {

    private final String miniGameId;
    private final String eventId;
    private final String difficulty;
    private final Map<String, Object> parameters;

    public MiniGameStartRequest(String miniGameId, String eventId, String difficulty, Map<String, Object> parameters) {
        this.miniGameId = miniGameId;
        this.eventId = eventId;
        this.difficulty = difficulty;
        this.parameters = Map.copyOf(parameters);
    }

    public String getMiniGameId() {
        return miniGameId;
    }

    public String getEventId() {
        return eventId;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }
}
