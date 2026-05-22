package zuul.minigame.api;

import java.util.Map;

public class MiniGameResponse {

    private final String text;
    private final boolean finished;
    private final MiniGameResult result;
    private final Map<String, Object> payload;

    public MiniGameResponse(String text, boolean finished, MiniGameResult result, Map<String, Object> payload) {
        this.text = text;
        this.finished = finished;
        this.result = result;
        this.payload = Map.copyOf(payload);
    }

    public String getText() {
        return text;
    }

    public boolean isFinished() {
        return finished;
    }

    public MiniGameResult getResult() {
        return result;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }
}
