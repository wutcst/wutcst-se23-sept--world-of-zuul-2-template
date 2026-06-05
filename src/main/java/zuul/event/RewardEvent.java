package zuul.event;

import zuul.core.GameContext;

public class RewardEvent implements GameEvent {

    private final String eventId;
    private final String itemId;
    private final String text;

    public RewardEvent(String eventId, String itemId, String text) {
        this.eventId = eventId;
        this.itemId = itemId;
        this.text = text;
    }

    @Override
    public String getEventId() {
        return eventId;
    }

    @Override
    public EventResult trigger(GameContext context) {
        context.getPlayer().getInventory().addItem(itemId);
        return EventResult.message(text + " Item gained: " + itemId + ".");
    }
}
