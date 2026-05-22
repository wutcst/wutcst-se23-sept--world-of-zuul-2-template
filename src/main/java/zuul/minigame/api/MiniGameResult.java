package zuul.minigame.api;

import java.util.Map;

public class MiniGameResult {

    private final MiniGameResultType type;
    private final int score;
    private final Map<String, Object> data;

    public MiniGameResult(MiniGameResultType type, int score, Map<String, Object> data) {
        this.type = type;
        this.score = score;
        this.data = Map.copyOf(data);
    }

    public MiniGameResultType getType() {
        return type;
    }

    public int getScore() {
        return score;
    }

    public Map<String, Object> getData() {
        return data;
    }
}
