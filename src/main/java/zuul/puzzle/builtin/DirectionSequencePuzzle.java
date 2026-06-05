package zuul.puzzle.builtin;

import zuul.puzzle.Puzzle;
import zuul.puzzle.PuzzleContext;
import zuul.puzzle.PuzzleResult;
import zuul.puzzle.PuzzleResultType;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class DirectionSequencePuzzle implements Puzzle {

    private static final List<String> CORRECT_SEQUENCE = List.of("south", "north", "east", "west");

    @Override
    public String getPuzzleId() {
        return "rune_direction_sequence";
    }

    @Override
    public String getDescription() {
        return "Runes mark north=1, east=2, west=5, south=6. The clue says fate begins with six. Try a four-direction answer.";
    }

    @Override
    public PuzzleResult attempt(String input, PuzzleContext context) {
        List<String> sequence = Arrays.stream(input.trim().toLowerCase().split("\\s+"))
                .filter(token -> !token.isBlank())
                .toList();

        if (sequence.equals(CORRECT_SEQUENCE)) {
            context.getGameContext().getWorldState().setBoolean("altar_gate_open", true);
            return new PuzzleResult(
                    PuzzleResultType.SOLVED,
                    "The rune floor clicks into order. The altar path is now stable.",
                    Map.of()
            );
        }

        int errors = context.getGameContext().getWorldState().incrementInt("rune_error_count");
        if (errors >= 3) {
            context.getGameContext().getPlayer().damage(2);
            context.getGameContext().getWorldState().setBoolean("rune_disordered", true);
            return new PuzzleResult(
                    PuzzleResultType.FAILED,
                    "The rune order collapses for the third time. You take 2 damage.",
                    Map.of("errors", errors)
            );
        }

        return new PuzzleResult(
                PuzzleResultType.FAILED,
                "The runes flare and reset. Error count: " + errors + "/3.",
                Map.of("errors", errors)
        );
    }

    @Override
    public boolean isSolved(PuzzleContext context) {
        return context.getGameContext().getWorldState().getBoolean("altar_gate_open");
    }
}
