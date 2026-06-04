package zuul.minigame.bridge;

import zuul.minigame.api.MiniGameMessage;
import zuul.minigame.api.MiniGameResponse;

public class MiniGameRouter {

    private final MiniGameBridge bridge;

    public MiniGameRouter(MiniGameBridge bridge) {
        this.bridge = bridge;
    }

    public MiniGameResponse route(MiniGameMessage message) {
        return bridge.dispatch(message);
    }
}
