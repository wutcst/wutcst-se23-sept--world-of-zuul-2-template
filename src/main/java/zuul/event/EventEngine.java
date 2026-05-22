package zuul.event;

import zuul.core.GameContext;
import zuul.minigame.api.MiniGameResult;

import java.util.HashMap;
import java.util.Map;

public class EventEngine {

    private final Map<String, GameEvent> events = new HashMap<>();
    private final MiniGameResultResolver resultResolver;

    public EventEngine(MiniGameResultResolver resultResolver) {
        this.resultResolver = resultResolver;
    }

    public void register(GameEvent event) {
        events.put(event.getEventId(), event);
    }

    public EventResult triggerRoomEvent(GameContext context) {
        String eventId = context.getCurrentRoom().getEventId();
        if (eventId == null || context.getWorldState().getBoolean("event_completed." + eventId)) {
            return EventResult.none();
        }
        return trigger(eventId, context);
    }

    public EventResult trigger(String eventId, GameContext context) {
        GameEvent event = events.get(eventId);
        if (event == null) {
            return EventResult.none();
        }
        EventResult result = event.trigger(context);
        if (result.getType() == EventResultType.MESSAGE || result.getType() == EventResultType.GAME_COMPLETED) {
            context.getWorldState().setBoolean("event_completed." + eventId, true);
        }
        return result;
    }

    public String applyMiniGameResult(String eventId, MiniGameResult result, GameContext context) {
        String text = resultResolver.resolve(eventId, result, context);
        context.getWorldState().setBoolean("event_completed." + eventId, true);
        return text;
    }
}
