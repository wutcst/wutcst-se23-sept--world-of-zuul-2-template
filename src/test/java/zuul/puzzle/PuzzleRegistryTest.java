package zuul.puzzle;

import org.junit.jupiter.api.Test;
import zuul.puzzle.builtin.ItemCombinationPuzzle;

import static org.junit.jupiter.api.Assertions.assertThrows;

class PuzzleRegistryTest {

    @Test
    void duplicatePuzzleIdsAreRejected() {
        PuzzleRegistry registry = new PuzzleRegistry();
        registry.register(new ItemCombinationPuzzle());

        assertThrows(IllegalArgumentException.class, () -> registry.register(new ItemCombinationPuzzle()));
    }
}
