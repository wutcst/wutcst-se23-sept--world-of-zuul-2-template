package zuul.minigame.bridge;

import zuul.minigame.api.MiniGameMessage;
import zuul.minigame.api.MiniGameModule;
import zuul.minigame.api.MiniGameResponse;
import zuul.minigame.api.MiniGameSession;
import zuul.minigame.api.MiniGameStartRequest;
import zuul.minigame.api.MiniGameViewState;

public class MiniGameBridge {

    private final MiniGameRegistry registry;
    private final MiniGameSessionManager sessionManager;

    public MiniGameBridge(MiniGameRegistry registry, MiniGameSessionManager sessionManager) {
        this.registry = registry;
        this.sessionManager = sessionManager;
    }

    public MiniGameResponse startMiniGame(MiniGameStartRequest request) {
        MiniGameModule module = registry.getModule(request.getMiniGameId());
        MiniGameSession session = module.createSession(request);
        sessionManager.addSession(session);
        return session.start();
    }

    public MiniGameResponse dispatch(MiniGameMessage message) {
        MiniGameSession session = sessionManager.getSession(message.getSessionId());
        MiniGameResponse response = session.handleMessage(message);
        if (response.isFinished()) {
            sessionManager.removeSession(message.getSessionId());
        }
        return response;
    }

    public MiniGameResponse refresh(String sessionId) {
        MiniGameSession session = sessionManager.findSession(sessionId);
        if (session == null) {
            return null;
        }
        MiniGameResponse response = session.refresh();
        if (response != null && response.isFinished()) {
            sessionManager.removeSession(sessionId);
        }
        return response;
    }

    public MiniGameViewState viewState(String sessionId) {
        MiniGameSession session = sessionManager.findSession(sessionId);
        return session == null ? null : session.viewState();
    }

    public void cancel(String sessionId) {
        sessionManager.removeSession(sessionId);
    }
}
