package zuul.minigame.bridge;

import zuul.minigame.api.MiniGameSession;

import java.util.HashMap;
import java.util.Map;

public class MiniGameSessionManager {

    private final Map<String, MiniGameSession> sessions = new HashMap<>();

    public void addSession(MiniGameSession session) {
        sessions.put(session.getSessionId(), session);
    }

    public MiniGameSession getSession(String sessionId) {
        MiniGameSession session = sessions.get(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Mini game session not found: " + sessionId);
        }
        return session;
    }

    public MiniGameSession findSession(String sessionId) {
        return sessions.get(sessionId);
    }

    public boolean hasSession(String sessionId) {
        return sessions.containsKey(sessionId);
    }

    public void removeSession(String sessionId) {
        sessions.remove(sessionId);
    }
}
