package zuul.battle;

import org.junit.jupiter.api.Test;
import zuul.player.Player;
import zuul.state.WorldState;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BattleSystemTest {

    @Test
    void finalBossBattleContinuesUntilBossDies() {
        Player player = new Player("Tester", 10);
        BattleSystem battleSystem = new BattleSystem(new BossFactory(), new DamageCalculator() {
            @Override
            public int calculateBossDamage(Boss boss) {
                return 50;
            }

            @Override
            public int calculatePlayerDamage(Player player, Boss boss) {
                return 3;
            }
        });

        CombatResult result = battleSystem.fightFinalBoss(player, new WorldState());

        assertTrue(result.playerWon());
        assertEquals(7, player.getHealth());
        assertTrue(result.description().contains("lasts 2 turns"));
        assertTrue(result.description().contains("Lord of Zuul 0"));
    }

    @Test
    void finalBossBattleContinuesUntilPlayerDies() {
        Player player = new Player("Tester", 10);
        BattleSystem battleSystem = new BattleSystem(new BossFactory(), new DamageCalculator() {
            @Override
            public int calculateBossDamage(Boss boss) {
                return 1;
            }

            @Override
            public int calculatePlayerDamage(Player player, Boss boss) {
                return 8;
            }
        });

        CombatResult result = battleSystem.fightFinalBoss(player, new WorldState());

        assertFalse(result.playerWon());
        assertEquals(0, player.getHealth());
        assertTrue(result.description().contains("lasts 2 turns"));
        assertTrue(result.description().contains("Tester 0"));
    }
}
