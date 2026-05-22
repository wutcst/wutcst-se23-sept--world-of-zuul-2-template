package zuul.custom;

import zuul.core.GameContext;
import zuul.event.EventResult;
import zuul.event.GameEvent;

public class CustomEndingEvent implements GameEvent {

    private final String eventId;
    private final String text;

    public CustomEndingEvent(String eventId, String text) {
        this.eventId = eventId;
        this.text = text;
    }

    @Override
    public String getEventId() {
        return eventId;
    }

    @Override
    public EventResult trigger(GameContext context) {
        return EventResult.gameCompleted(text);
    }
}
