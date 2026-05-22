package zuul.puzzle;

import java.util.Map;

public class PuzzleResult {

    private final PuzzleResultType type;
    private final String message;
    private final Map<String, Object> data;

    public PuzzleResult(PuzzleResultType type, String message, Map<String, Object> data) {
        this.type = type;
        this.message = message;
        this.data = Map.copyOf(data);
    }

    public PuzzleResultType getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, Object> getData() {
        return data;
    }
}
