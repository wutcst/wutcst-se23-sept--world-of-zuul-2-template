package zuul.puzzle;

import org.junit.jupiter.api.Test;
import zuul.core.GameContext;
import zuul.player.Player;
import zuul.puzzle.builtin.DirectionSequencePuzzle;
import zuul.state.WorldState;
import zuul.world.Room;
import zuul.world.WorldMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DirectionSequencePuzzleTest {

    @Test
    void solvesRuneSequenceAndOpensAltarGate() {
        Room room = new Room("rune_floor", "Rune Floor", "test");
        WorldState worldState = new WorldState();
        GameContext context = new GameContext(new Player("Tester", 20), new WorldMap(room), room, worldState);

        PuzzleResult result = new DirectionSequencePuzzle().attempt(
                "south north east west",
                new PuzzleContext(context)
        );

        assertEquals(PuzzleResultType.SOLVED, result.getType());
        assertTrue(worldState.getBoolean("altar_gate_open"));
    }
}
