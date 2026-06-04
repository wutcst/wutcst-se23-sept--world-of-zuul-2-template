package zuul.puzzle.builtin;

import zuul.puzzle.Puzzle;
import zuul.puzzle.PuzzleContext;
import zuul.puzzle.PuzzleResult;
import zuul.puzzle.PuzzleResultType;

import java.util.Map;

public class PasswordPuzzle implements Puzzle {

    @Override
    public String getPuzzleId() {
        return "mirror_number_door";
    }

    @Override
    public String getDescription() {
        return "The mirror reads: 'Do not seek the largest number. Arrive exactly.' Try `answer 21` if the clues make sense.";
    }

    @Override
    public PuzzleResult attempt(String input, PuzzleContext context) {
        String normalized = input.trim();
        if (!context.getGameContext().getPlayer().getInventory().contains("library_note")) {
            return new PuzzleResult(
                    PuzzleResultType.NEED_MORE_CLUE,
                    "The mirror stays cloudy. A library clue may explain the number.",
                    Map.of()
            );
        }

        if ("21".equals(normalized)) {
            context.getGameContext().getWorldState().setBoolean("mirror_door_open", true);
            return new PuzzleResult(
                    PuzzleResultType.SOLVED,
                    "The mirror accepts 21. A hidden point trial begins.",
                    Map.of("startEventId", "mirror_room_event")
            );
        }

        context.getGameContext().getWorldState().setBoolean("mirror_failed_once", true);
        return new PuzzleResult(
                PuzzleResultType.FAILED,
                "The mirror rejects the number, but the cracked reflection reveals another possible route.",
                Map.of()
        );
    }

    @Override
    public boolean isSolved(PuzzleContext context) {
        return context.getGameContext().getWorldState().getBoolean("mirror_door_open");
    }
}
