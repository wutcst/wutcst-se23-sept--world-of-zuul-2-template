package zuul.battle;

import zuul.player.Player;

public class DamageCalculator {

    public int calculateBossDamage(Boss boss) {
        return Math.max(4, 14 - boss.traitCount() * 2);
    }

    public int calculatePlayerDamage(Player player, Boss boss) {
        int damage = 4 + boss.traitCount() * 3;
        if (boss.hasTrait("rage_phase")) {
            damage += 2;
        }
        return damage;
    }
}
