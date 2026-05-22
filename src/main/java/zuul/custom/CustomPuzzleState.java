package zuul.custom;

public class CustomPuzzleState {

    private final String eventId;
    private final CustomEventConfig puzzle;
    private int attempts;

    public CustomPuzzleState(String eventId, CustomEventConfig puzzle) {
        this.eventId = eventId;
        this.puzzle = puzzle;
    }

    public String getEventId() {
        return eventId;
    }

    public CustomEventConfig getPuzzle() {
        return puzzle;
    }

    public int getAttempts() {
        return attempts;
    }

    public int incrementAttempts() {
        attempts++;
        return attempts;
    }
}
