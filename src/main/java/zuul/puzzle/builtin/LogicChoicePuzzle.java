package zuul.puzzle.builtin;

import zuul.puzzle.Puzzle;
import zuul.puzzle.PuzzleContext;
import zuul.puzzle.PuzzleResult;
import zuul.puzzle.PuzzleResultType;

import java.util.Map;

public class LogicChoicePuzzle implements Puzzle {

    @Override
    public String getPuzzleId() {
        return "triple_seal_gate";
    }

    @Override
    public String getDescription() {
        return "Three seals ask for proof: two fate shards, the soul bell, or a broken fate strong enough to face the throne.";
    }

    @Override
    public PuzzleResult attempt(String input, PuzzleContext context) {
        if (!"open".equalsIgnoreCase(input.trim())) {
            return new PuzzleResult(PuzzleResultType.NEED_MORE_CLUE, "Try `answer open` when you are ready to test the seals.", Map.of());
        }

        int shards = countShards(context);
        boolean hasSoulBell = context.getGameContext().getPlayer().getInventory().contains("soul_bell");
        boolean brokenFate = context.getGameContext().getWorldState().getBoolean("altar_corrupted")
                || context.getGameContext().getPlayer().hasStatus("curse");

        if (shards >= 2 || hasSoulBell || brokenFate) {
            context.getGameContext().getWorldState().setBoolean("triple_seal_open", true);
            context.getGameContext().getPlayer().getInventory().addItem("nameless_badge");
            return new PuzzleResult(PuzzleResultType.SOLVED, "The three seals unlock. The throne room waits beyond.", Map.of());
        }

        return new PuzzleResult(
                PuzzleResultType.LOCKED,
                "The seals remain shut. You need at least two shards, the soul_bell, or a broken fate route.",
                Map.of("shards", shards)
        );
    }

    private int countShards(PuzzleContext context) {
        int shards = 0;
        if (context.getGameContext().getWorldState().getBoolean("memory_shard")) {
            shards++;
        }
        if (context.getGameContext().getWorldState().getBoolean("order_shard")) {
            shards++;
        }
        if (context.getGameContext().getWorldState().getBoolean("soul_shard")) {
            shards++;
        }
        return shards;
    }

    @Override
    public boolean isSolved(PuzzleContext context) {
        return context.getGameContext().getWorldState().getBoolean("triple_seal_open");
    }
}
