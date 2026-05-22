package zuul.app;

import zuul.core.Game;
import zuul.core.GameFactory;

public class Main {

    public static void main(String[] args) {
        Game game = new GameFactory().createGame();
        game.start();
    }
}
