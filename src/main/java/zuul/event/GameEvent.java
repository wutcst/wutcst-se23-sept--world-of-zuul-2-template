package zuul.event;

import zuul.core.GameContext;

public interface GameEvent {

    String getEventId();

    EventResult trigger(GameContext context);
}
