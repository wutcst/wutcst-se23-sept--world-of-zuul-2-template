package zuul.custom;

import zuul.core.GameContext;
import zuul.event.EventResult;
import zuul.event.GameEvent;

public class CustomBattleEvent implements GameEvent {

    private final String eventId;
    private final CustomEnemyConfig enemy;
    private final String rewardItemId;
    private final CustomEventConfig eventConfig;

    public CustomBattleEvent(String eventId, CustomEnemyConfig enemy, String rewardItemId) {
        this(eventId, enemy, rewardItemId, null);
    }

    public CustomBattleEvent(String eventId, CustomEnemyConfig enemy, String rewardItemId, CustomEventConfig eventConfig) {
        this.eventId = eventId;
        this.enemy = enemy;
        this.rewardItemId = rewardItemId;
        this.eventConfig = eventConfig;
    }

    @Override
    public String getEventId() {
        return eventId;
    }

    @Override
    public EventResult trigger(GameContext context) {
        CustomBattleState state = new CustomBattleState(
                eventId,
                enemy,
                rewardItemId,
                eventConfig == null ? null : eventConfig.getOnWin(),
                eventConfig == null ? null : eventConfig.getOnLose()
        );
        context.startCustomBattle(state);
        return EventResult.message("Custom battle started: " + enemy.getName()
                + "\nEnemy HP: " + enemy.getMaxHp()
                + "\nTraits: " + (enemy.getTraits().isEmpty() ? "none" : String.join(", ", enemy.getTraits()))
                + "\nCommands: attack, defend, roll, use <item>, status, flee.");
    }
}
