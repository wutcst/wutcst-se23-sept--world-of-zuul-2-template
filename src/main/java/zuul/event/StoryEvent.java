package zuul.event;

import zuul.core.GameContext;

public class StoryEvent implements GameEvent {

    private final String eventId;
    private final String text;

    public StoryEvent(String eventId, String text) {
        this.eventId = eventId;
        this.text = text;
    }

    @Override
    public String getEventId() {
        return eventId;
    }

    @Override
    public EventResult trigger(GameContext context) {
        return EventResult.message(text);
    }
}
