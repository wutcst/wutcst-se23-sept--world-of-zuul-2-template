package zuul.battle;

import org.junit.jupiter.api.Test;
import zuul.state.WorldState;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BossFactoryTest {

    @Test
    void bossTraitsReflectWorldStateWeaknessFlags() {
        WorldState worldState = new WorldState();
        worldState.setBoolean("boss_mirror_weakened", true);
        worldState.setBoolean("boss_dice_weakened", true);

        Boss boss = new BossFactory().createFinalBoss(worldState);

        assertFalse(boss.hasTrait("mirror_counter"));
        assertFalse(boss.hasTrait("dice_distortion"));
        assertTrue(boss.hasTrait("black_armor"));
        assertTrue(boss.hasTrait("rage_phase"));
    }
}
