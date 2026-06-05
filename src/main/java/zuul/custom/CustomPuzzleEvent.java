package zuul.custom;

import zuul.core.GameContext;
import zuul.event.EventResult;
import zuul.event.GameEvent;

public class CustomPuzzleEvent implements GameEvent {

    private final String eventId;
    private final CustomEventConfig puzzle;

    public CustomPuzzleEvent(String eventId, CustomEventConfig puzzle) {
        this.eventId = eventId;
        this.puzzle = puzzle;
    }

    @Override
    public String getEventId() {
        return eventId;
    }

    @Override
    public EventResult trigger(GameContext context) {
        if (context.getWorldState().getBoolean("custom.puzzle.solved." + puzzleId())) {
            return EventResult.message("This puzzle has already been solved.");
        }
        context.startCustomPuzzle(new CustomPuzzleState(eventId, puzzle));
        return EventResult.noneMessage("Puzzle: " + puzzle.getPrompt() + "\nUse `answer <text>`.");
    }

    private String puzzleId() {
        return puzzle.getId() == null || puzzle.getId().isBlank() ? eventId : puzzle.getId();
    }
}
