package zuul.puzzle.builtin;

import zuul.puzzle.Puzzle;
import zuul.puzzle.PuzzleContext;
import zuul.puzzle.PuzzleResult;
import zuul.puzzle.PuzzleResultType;

import java.util.Map;

public class ItemCombinationPuzzle implements Puzzle {

    @Override
    public String getPuzzleId() {
        return "soul_bell_formula";
    }

    @Override
    public String getDescription() {
        return "The bench inscription says: 'A bell needs form, soul, and binding.'";
    }

    @Override
    public PuzzleResult attempt(String input, PuzzleContext context) {
        if (!"soul_bell".equalsIgnoreCase(input.trim())) {
            return new PuzzleResult(PuzzleResultType.NEED_MORE_CLUE, "The workshop recognizes only the soul bell formula.", Map.of());
        }
        return new PuzzleResult(PuzzleResultType.PARTIAL, "Use `craft soul_bell` to attempt the formula.", Map.of());
    }

    @Override
    public boolean isSolved(PuzzleContext context) {
        return context.getGameContext().getPlayer().getInventory().contains("soul_bell");
    }
}
