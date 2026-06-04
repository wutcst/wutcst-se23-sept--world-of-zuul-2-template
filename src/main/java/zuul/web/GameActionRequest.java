package zuul.web;

import java.util.HashMap;
import java.util.Map;

public class GameActionRequest {

    private GameAction type;
    private Map<String, Object> payload = new HashMap<>();

    public GameAction getType() {
        return type;
    }

    public void setType(GameAction type) {
        this.type = type;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }

    public void setPayload(Map<String, ?> payload) {
        this.payload = payload == null ? new HashMap<>() : new HashMap<>(payload);
    }

    public String value(String key) {
        Object value = payload.get(key);
        return value == null ? "" : String.valueOf(value);
    }

    public Map<String, Object> objectPayload() {
        return Map.copyOf(payload);
    }
}
