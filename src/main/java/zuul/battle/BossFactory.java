package zuul.battle;

import zuul.state.WorldState;

public class BossFactory {

    public Boss createFinalBoss(WorldState worldState) {
        Boss boss = new Boss("Lord of Zuul", 90);
        boss.addTrait(new BossTrait("black_armor", "Reduces incoming damage."));
        boss.addTrait(new BossTrait("mirror_counter", "Reflects reckless attacks."));
        boss.addTrait(new BossTrait("dice_distortion", "Bends fate rolls against the player."));
        boss.addTrait(new BossTrait("rage_phase", "Enters a late battle frenzy."));

        if (worldState.getBoolean("boss_armor_weakened")) {
            boss.removeTrait("black_armor");
        }
        if (worldState.getBoolean("boss_mirror_weakened")) {
            boss.removeTrait("mirror_counter");
        }
        if (worldState.getBoolean("boss_dice_weakened")) {
            boss.removeTrait("dice_distortion");
        }
        return boss;
    }
}
