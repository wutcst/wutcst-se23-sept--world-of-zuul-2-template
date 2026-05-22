package zuul.custom;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import zuul.player.Player;
import zuul.state.WorldState;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class LegacyBossArchive {

    private final Path archivePath;
    private final ObjectMapper objectMapper;

    public LegacyBossArchive(Path archivePath) {
        this.archivePath = archivePath;
        this.objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void saveFromPlayer(Player player, WorldState worldState) {
        LegacyBossConfig config = new LegacyBossConfig();
        config.setName("Legacy Overlord");
        config.setMaxHp(Math.max(60, 80 + player.getInventory().getItems().size() * 4));
        config.setAttack(worldState.getBoolean("boss_empowered") ? 13 : 10);
        config.setDefense(worldState.getBoolean("boss_armor_weakened") ? 2 : 5);
        config.setDiceBonus(worldState.getBoolean("boss_dice_weakened") ? 0 : 1);
        config.setTraits(legacyTraits(player, worldState));
        config.setInheritedItems(new ArrayList<>(player.getInventory().getItems()));

        try {
            Path parent = archivePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            objectMapper.writeValue(archivePath.toFile(), config);
            archiveEnemy(loadAsEnemy(), "main_story");
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to save legacy boss: " + ex.getMessage(), ex);
        }
    }

    public void archiveEnemy(CustomEnemyConfig enemy, String sourceChapterId) {
        if (enemy == null) {
            return;
        }
        try {
            Files.createDirectories(archiveDirectory());
            LegacyBossConfig config = new LegacyBossConfig();
            config.setSource(sourceChapterId == null || sourceChapterId.isBlank() ? "custom" : sourceChapterId);
            config.setName(enemy.getName());
            config.setMaxHp(enemy.getMaxHp());
            config.setAttack(enemy.getAttack());
            config.setDefense(enemy.getDefense());
            config.setDiceBonus(enemy.getDiceBonus());
            config.setTraits(enemy.getTraits());
            String id = bossId(enemy);
            objectMapper.writeValue(archiveDirectory().resolve(id + ".json").toFile(), config);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to archive boss: " + ex.getMessage(), ex);
        }
    }

    public CustomEnemyConfig loadAsEnemy() {
        if (!Files.exists(archivePath)) {
            throw new IllegalStateException("Legacy boss archive not found: " + archivePath);
        }
        try {
            LegacyBossConfig legacy = objectMapper.readValue(archivePath.toFile(), LegacyBossConfig.class);
            CustomEnemyConfig enemy = new CustomEnemyConfig();
            enemy.setSource("legacy_boss");
            enemy.setEnemyId("legacy_boss");
            enemy.setName(legacy.getName());
            enemy.setMaxHp(legacy.getMaxHp());
            enemy.setAttack(legacy.getAttack());
            enemy.setDefense(legacy.getDefense());
            enemy.setDiceBonus(legacy.getDiceBonus());
            enemy.setTraits(legacy.getTraits());
            return enemy;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to load legacy boss: " + ex.getMessage(), ex);
        }
    }

    public Optional<CustomEnemyConfig> loadArchivedEnemy(String bossId) {
        if ("legacy_boss".equals(bossId) && Files.exists(archivePath)) {
            return Optional.of(loadAsEnemy());
        }
        Path path = archiveDirectory().resolve(sanitize(bossId) + ".json");
        if (!Files.exists(path)) {
            return Optional.empty();
        }
        try {
            LegacyBossConfig legacy = objectMapper.readValue(path.toFile(), LegacyBossConfig.class);
            CustomEnemyConfig enemy = new CustomEnemyConfig();
            enemy.setSource(legacy.getSource());
            enemy.setEnemyId(sanitize(bossId));
            enemy.setName(legacy.getName());
            enemy.setMaxHp(legacy.getMaxHp());
            enemy.setAttack(legacy.getAttack());
            enemy.setDefense(legacy.getDefense());
            enemy.setDiceBonus(legacy.getDiceBonus());
            enemy.setTraits(legacy.getTraits());
            return Optional.of(enemy);
        } catch (IOException ex) {
            return Optional.empty();
        }
    }

    public String listArchivedBosses() {
        List<String> entries = new ArrayList<>();
        if (Files.exists(archivePath)) {
            entries.add("legacy_boss - Legacy Overlord");
        }
        if (Files.isDirectory(archiveDirectory())) {
            try (Stream<Path> stream = Files.list(archiveDirectory())) {
                stream.filter(path -> path.getFileName().toString().endsWith(".json"))
                        .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                        .forEach(path -> entries.add(path.getFileName().toString().replaceFirst("\\.json$", "")));
            } catch (IOException ignored) {
                // Fall through with what we have.
            }
        }
        if (entries.isEmpty()) {
            return "No archived bosses found.";
        }
        return "Archived bosses:\n- " + String.join("\n- ", entries);
    }

    public String describeArchivedBoss(String bossId) {
        return loadArchivedEnemy(bossId)
                .map(enemy -> "Boss: " + bossId
                        + "\nName: " + enemy.getName()
                        + "\nHP: " + enemy.getMaxHp()
                        + "\nAttack: " + enemy.getAttack()
                        + "\nDefense: " + enemy.getDefense()
                        + "\nDice Bonus: " + enemy.getDiceBonus()
                        + "\nTraits: " + (enemy.getTraits().isEmpty() ? "none" : String.join(", ", enemy.getTraits())))
                .orElse("Archived boss not found: " + bossId);
    }

    public String deleteArchivedBoss(String bossId) {
        if ("legacy_boss".equals(bossId)) {
            try {
                return Files.deleteIfExists(archivePath) ? "Deleted archived boss: legacy_boss" : "Archived boss not found: legacy_boss";
            } catch (IOException ex) {
                return "Delete failed: " + ex.getMessage();
            }
        }
        try {
            Path path = archiveDirectory().resolve(sanitize(bossId) + ".json");
            return Files.deleteIfExists(path) ? "Deleted archived boss: " + sanitize(bossId) : "Archived boss not found: " + bossId;
        } catch (IOException ex) {
            return "Delete failed: " + ex.getMessage();
        }
    }

    private List<String> legacyTraits(Player player, WorldState worldState) {
        List<String> traits = new ArrayList<>();
        traits.add("inherited_cycle");
        if (player.getInventory().contains("mirror_shard")) {
            traits.add("mirror_memory");
        }
        if (player.getInventory().contains("soul_bell")) {
            traits.add("bell_rage");
        }
        if (worldState.getBoolean("altar_corrupted")) {
            traits.add("corrupted_fate");
        }
        if (player.getInventory().contains("pure_seed")) {
            traits.add("stolen_seed");
        }
        return traits;
    }

    private Path archiveDirectory() {
        Path parent = archivePath.getParent();
        return parent == null ? Path.of("archives", "bosses") : parent.resolve("archives").resolve("bosses");
    }

    private String bossId(CustomEnemyConfig enemy) {
        if (enemy.getEnemyId() != null && !enemy.getEnemyId().isBlank()) {
            return sanitize(enemy.getEnemyId());
        }
        return sanitize(enemy.getName() == null || enemy.getName().isBlank() ? "custom_boss" : enemy.getName().toLowerCase().replace(' ', '_'));
    }

    private String sanitize(String value) {
        return value == null || value.isBlank() ? "boss" : value.replaceAll("[^A-Za-z0-9_-]", "_");
    }
}
