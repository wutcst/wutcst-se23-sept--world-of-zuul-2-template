package zuul.event;

import zuul.core.GameContext;

import java.util.List;

public class WorldFlagEvent implements GameEvent {

    private final String eventId;
    private final String text;
    private final List<String> items;
    private final List<String> flags;

    public WorldFlagEvent(String eventId, String text, List<String> items, List<String> flags) {
        this.eventId = eventId;
        this.text = text;
        this.items = List.copyOf(items);
        this.flags = List.copyOf(flags);
    }

    @Override
    public String getEventId() {
        return eventId;
    }

    @Override
    public EventResult trigger(GameContext context) {
        items.forEach(item -> context.getPlayer().getInventory().addItem(item));
        flags.forEach(flag -> context.getWorldState().setBoolean(flag, true));
        return EventResult.message(text);
    }
}
