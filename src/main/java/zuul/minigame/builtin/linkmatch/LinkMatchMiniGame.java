package zuul.minigame.builtin.linkmatch;

import zuul.minigame.api.MiniGameContext;
import zuul.minigame.api.MiniGameDescriptor;
import zuul.minigame.api.MiniGameModule;
import zuul.minigame.api.MiniGameSession;
import zuul.minigame.api.MiniGameStartRequest;

public class LinkMatchMiniGame implements MiniGameModule {

    @Override
    public MiniGameDescriptor getDescriptor() {
        return new MiniGameDescriptor(
                "link_match",
                "Rune Link Match",
                "Connect matching rune pairs before corruption spreads.",
                "1.0.0"
        );
    }

    @Override
    public void initialize(MiniGameContext context) {
        context.getOutput().println("[MiniGame] Rune link match loaded.");
    }

    @Override
    public MiniGameSession createSession(MiniGameStartRequest request) {
        return new LinkMatchSession(request);
    }
}
