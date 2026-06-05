package zuul.puzzle;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class PuzzleRegistry {

    private final Map<String, Puzzle> puzzles = new HashMap<>();

    public void register(Puzzle puzzle) {
        if (puzzles.containsKey(puzzle.getPuzzleId())) {
            throw new IllegalArgumentException("Duplicate puzzle id: " + puzzle.getPuzzleId());
        }
        puzzles.put(puzzle.getPuzzleId(), puzzle);
    }

    public Puzzle get(String puzzleId) {
        return puzzles.get(puzzleId);
    }

    public Collection<Puzzle> allPuzzles() {
        return puzzles.values();
    }
}
