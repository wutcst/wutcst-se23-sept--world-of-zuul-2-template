package zuul.event;

public class EventResult {

    private final EventResultType type;
    private final String text;
    private final String sessionId;

    private EventResult(EventResultType type, String text, String sessionId) {
        this.type = type;
        this.text = text;
        this.sessionId = sessionId;
    }

    public static EventResult none() {
        return new EventResult(EventResultType.NONE, "", null);
    }

    public static EventResult message(String text) {
        return new EventResult(EventResultType.MESSAGE, text, null);
    }

    public static EventResult noneMessage(String text) {
        return new EventResult(EventResultType.MESSAGE, text, null);
    }

    public static EventResult miniGameStarted(String text, String sessionId) {
        return new EventResult(EventResultType.MINI_GAME_STARTED, text, sessionId);
    }

    public static EventResult gameCompleted(String text) {
        return new EventResult(EventResultType.GAME_COMPLETED, text, null);
    }

    public EventResultType getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    public String getSessionId() {
        return sessionId;
    }
}
