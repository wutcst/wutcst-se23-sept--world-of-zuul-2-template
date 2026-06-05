package zuul.puzzle;

import zuul.core.GameContext;

public class PuzzleContext {

    private final GameContext gameContext;

    public PuzzleContext(GameContext gameContext) {
        this.gameContext = gameContext;
    }

    public GameContext getGameContext() {
        return gameContext;
    }
}
