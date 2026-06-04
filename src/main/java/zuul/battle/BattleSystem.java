package zuul.battle;

import zuul.player.Player;
import zuul.state.WorldState;

public class BattleSystem {

    private final BossFactory bossFactory;
    private final DamageCalculator damageCalculator;

    public BattleSystem(BossFactory bossFactory, DamageCalculator damageCalculator) {
        this.bossFactory = bossFactory;
        this.damageCalculator = damageCalculator;
    }

    public CombatResult fightFinalBoss(Player player, WorldState worldState) {
        Boss boss = bossFactory.createFinalBoss(worldState);
        int playerDamage = damageCalculator.calculateBossDamage(boss);
        int incomingDamage = damageCalculator.calculatePlayerDamage(player, boss);

        if (player.getInventory().contains("soul_bell") || worldState.getBoolean("soul_bell_readied")) {
            incomingDamage -= 4;
            playerDamage += 4;
        }
        if (player.getInventory().contains("mirror_shard")) {
            playerDamage += 2;
        }
        if (worldState.getBoolean("boss_empowered")) {
            incomingDamage += 3;
        }
        incomingDamage = Math.max(1, incomingDamage);

        int turns = 0;
        while (player.isAlive() && boss.isAlive()) {
            turns++;
            boss.damage(playerDamage);
            if (!boss.isAlive()) {
                break;
            }
            player.damage(incomingDamage);
        }

        boolean playerWon = player.isAlive() && !boss.isAlive();
        String text = "Final battle against " + boss.getName()
                + ". Active boss traits: " + boss.describeTraits()
                + ". The fight lasts " + turns + " turns"
                + ". You deal " + playerDamage + " damage per turn"
                + " and take " + incomingDamage + " damage per counterattack"
                + ". Final HP: " + player.getName() + " " + player.getHealth()
                + ", " + boss.getName() + " " + boss.getHealth() + ".";
        text += playerWon ? " Zuul falls." : " Zuul endures.";
        return new CombatResult(playerWon, text);
    }
}
