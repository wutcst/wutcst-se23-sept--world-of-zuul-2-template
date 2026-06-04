package zuul.puzzle;

public interface Puzzle {

    String getPuzzleId();

    String getDescription();

    PuzzleResult attempt(String input, PuzzleContext context);

    boolean isSolved(PuzzleContext context);
}
