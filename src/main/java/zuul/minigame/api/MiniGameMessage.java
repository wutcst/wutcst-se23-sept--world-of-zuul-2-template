package zuul.minigame.api;

import java.util.Map;

public class MiniGameMessage {

    private final String sessionId;
    private final MiniGameMessageType type;
    private final String content;
    private final Map<String, Object> payload;

    public MiniGameMessage(String sessionId, MiniGameMessageType type, String content, Map<String, Object> payload) {
        this.sessionId = sessionId;
        this.type = type;
        this.content = content;
        this.payload = Map.copyOf(payload);
    }

    public String getSessionId() {
        return sessionId;
    }

    public MiniGameMessageType getType() {
        return type;
    }

    public String getContent() {
        return content;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }
}
