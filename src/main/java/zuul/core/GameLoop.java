package zuul.core;

import zuul.io.GameInput;

public class GameLoop {

    private final GameInput input;
    private final Game game;

    public GameLoop(GameInput input, Game game) {
        this.input = input;
        this.game = game;
    }

    public void run() {
        while (!game.isOver()) {
            game.handleInput(input.readLine());
        }
    }
}
