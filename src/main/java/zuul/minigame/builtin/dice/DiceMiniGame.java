package zuul.minigame.builtin.dice;

import zuul.minigame.api.MiniGameContext;
import zuul.minigame.api.MiniGameDescriptor;
import zuul.minigame.api.MiniGameModule;
import zuul.minigame.api.MiniGameSession;
import zuul.minigame.api.MiniGameStartRequest;

public class DiceMiniGame implements MiniGameModule {

    @Override
    public MiniGameDescriptor getDescriptor() {
        return new MiniGameDescriptor(
                "dice_check",
                "Double Dice Check",
                "Roll 2D6 and resolve fate by result tier.",
                "1.0.0"
        );
    }

    @Override
    public void initialize(MiniGameContext context) {
        context.getOutput().println("[MiniGame] Dice check loaded.");
    }

    @Override
    public MiniGameSession createSession(MiniGameStartRequest request) {
        return new DiceMiniGameSession(request);
    }
}
