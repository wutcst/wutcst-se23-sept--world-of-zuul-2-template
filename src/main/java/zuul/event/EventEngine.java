package zuul.event;

import zuul.core.GameContext;
import zuul.minigame.api.MiniGameResult;
import zuul.minigame.api.MiniGameResultType;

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
            completeEvent(eventId, context);
            return EventResult.none();
        }
        EventResult result = event.trigger(context);
        if (result.getType() != EventResultType.MINI_GAME_STARTED && !hasDeferredWork(context)) {
            completeEvent(eventId, context);
        }
        return result;
    }

    public String applyMiniGameResult(String eventId, MiniGameResult result, GameContext context) {
        if (result != null && result.getType() == MiniGameResultType.CANCELLED) {
            return "The event waits, unresolved.";
        }
        String text = resultResolver.resolve(eventId, result, context);
        return text;
    }

    public void completeEvent(String eventId, GameContext context) {
        if (eventId == null || eventId.isBlank()) {
            return;
        }
        context.getWorldState().setBoolean("event_completed." + eventId, true);
        context.completeRoomEvent(eventId);
    }

    private boolean hasDeferredWork(GameContext context) {
        return context.hasActiveMiniGame()
                || context.hasPendingMiniGameOutcome()
                || context.hasActiveCustomBattle()
                || context.hasActiveCustomPuzzle()
                || context.hasActiveFinalChoices();
    }
}
