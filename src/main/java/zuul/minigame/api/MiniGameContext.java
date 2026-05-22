package zuul.minigame.api;

import zuul.io.GameOutput;

public class MiniGameContext {

    private final GameOutput output;

    public MiniGameContext(GameOutput output) {
        this.output = output;
    }

    public GameOutput getOutput() {
        return output;
    }
}
