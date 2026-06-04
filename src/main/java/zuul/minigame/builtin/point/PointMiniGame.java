package zuul.minigame.builtin.point;

import zuul.minigame.api.MiniGameContext;
import zuul.minigame.api.MiniGameDescriptor;
import zuul.minigame.api.MiniGameModule;
import zuul.minigame.api.MiniGameSession;
import zuul.minigame.api.MiniGameStartRequest;

public class PointMiniGame implements MiniGameModule {

    @Override
    public MiniGameDescriptor getDescriptor() {
        return new MiniGameDescriptor(
                "point_game",
                "Point Binding",
                "Choose numbers carefully to approach the target score.",
                "1.0.0"
        );
    }

    @Override
    public void initialize(MiniGameContext context) {
        context.getOutput().println("[MiniGame] Point binding loaded.");
    }

    @Override
    public MiniGameSession createSession(MiniGameStartRequest request) {
        return new PointMiniGameSession(request);
    }
}
