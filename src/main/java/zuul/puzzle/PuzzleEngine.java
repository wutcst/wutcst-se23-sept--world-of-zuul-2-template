package zuul.puzzle;

import zuul.core.GameContext;

import java.util.Map;

public class PuzzleEngine {

    private final PuzzleRegistry registry;

    public PuzzleEngine() {
        this(new PuzzleRegistry());
    }

    public PuzzleEngine(PuzzleRegistry registry) {
        this.registry = registry;
    }

    public void register(Puzzle puzzle) {
        registry.register(puzzle);
    }

    public PuzzleResult inspectCurrentPuzzle(GameContext context) {
        Puzzle puzzle = getCurrentPuzzle(context);
        if (puzzle == null) {
            return new PuzzleResult(PuzzleResultType.LOCKED, "There is no active puzzle here.", Map.of());
        }
        return new PuzzleResult(PuzzleResultType.PARTIAL, puzzle.getDescription(), Map.of("puzzleId", puzzle.getPuzzleId()));
    }

    public PuzzleResult attemptCurrentPuzzle(String input, GameContext context) {
        Puzzle puzzle = getCurrentPuzzle(context);
        if (puzzle == null) {
            return new PuzzleResult(PuzzleResultType.LOCKED, "There is no puzzle to answer here.", Map.of());
        }
        return puzzle.attempt(input, new PuzzleContext(context));
    }

    private Puzzle getCurrentPuzzle(GameContext context) {
        String puzzleId = context.getCurrentRoom().getPuzzleId();
        if (puzzleId == null) {
            return null;
        }
        return registry.get(puzzleId);
    }
}
