package zuul.custom;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import zuul.player.Player;
import zuul.state.WorldState;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyBossArchiveTest {

    @TempDir
    Path tempDir;

    @Test
    void savesAndLoadsLegacyBossAsCustomEnemy() {
        Player player = new Player("Tester", 20);
        player.getInventory().addItem("mirror_shard");
        player.getInventory().addItem("soul_bell");
        WorldState worldState = new WorldState();
        worldState.setBoolean("altar_corrupted", true);

        LegacyBossArchive archive = new LegacyBossArchive(tempDir.resolve("legacy-boss.json"));
        archive.saveFromPlayer(player, worldState);
        CustomEnemyConfig enemy = archive.loadAsEnemy();

        assertEquals("legacy_boss", enemy.getSource());
        assertTrue(enemy.getMaxHp() > 0);
        assertTrue(enemy.getTraits().contains("mirror_memory"));
        assertTrue(enemy.getTraits().contains("bell_rage"));
        assertTrue(enemy.getTraits().contains("corrupted_fate"));
    }
}
