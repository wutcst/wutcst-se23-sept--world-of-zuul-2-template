package zuul.event;

import zuul.battle.BattleSystem;
import zuul.battle.CombatResult;
import zuul.core.GameContext;
import zuul.ending.EndingResolver;
import zuul.ending.FinalChoiceProvider;

public class BossDoorEvent implements GameEvent {

    private final BattleSystem battleSystem;
    private final EndingResolver endingResolver;
    private final FinalChoiceProvider finalChoiceProvider;

    public BossDoorEvent(BattleSystem battleSystem, EndingResolver endingResolver, FinalChoiceProvider finalChoiceProvider) {
        this.battleSystem = battleSystem;
        this.endingResolver = endingResolver;
        this.finalChoiceProvider = finalChoiceProvider;
    }

    @Override
    public String getEventId() {
        return "boss_door_event";
    }

    @Override
    public EventResult trigger(GameContext context) {
        CombatResult result = battleSystem.fightFinalBoss(context.getPlayer(), context.getWorldState());
        if (result.playerWon()) {
            context.getWorldState().setBoolean("final_boss_defeated", true);
            context.getPlayer().getInventory().addItem("throne_fragment");
            context.setActiveFinalChoices(finalChoiceProvider.getAvailableChoices(context.getPlayer()));
            return EventResult.message(result.description() + "\n"
                    + "The Zuul Overlord falls. You gain throne_fragment.\n"
                    + "The Fate Core opens. Type `choices` to see your final options.");
        }
        return EventResult.gameCompleted(result.description() + "\n" + endingResolver.resolve(context.getPlayer(), context.getWorldState()));
    }
}
