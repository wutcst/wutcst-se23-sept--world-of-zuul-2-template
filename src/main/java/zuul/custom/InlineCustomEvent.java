package zuul.custom;

import zuul.core.GameContext;
import zuul.event.EventResult;
import zuul.event.GameEvent;

public class InlineCustomEvent implements GameEvent {

    private final String eventId;
    private final CustomEventConfig event;
    private final CustomEventExecutor executor;

    public InlineCustomEvent(String eventId, CustomEventConfig event, CustomEventExecutor executor) {
        this.eventId = eventId;
        this.event = event;
        this.executor = executor;
    }

    @Override
    public String getEventId() {
        return eventId;
    }

    @Override
    public EventResult trigger(GameContext context) {
        String text = executor.execute(event, context);
        return text.isBlank() ? EventResult.none() : EventResult.message(text);
    }
}
