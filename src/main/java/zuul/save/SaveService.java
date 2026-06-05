package zuul.save;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import zuul.core.GameContext;
import zuul.custom.CustomBattleState;
import zuul.world.Room;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class SaveService {

    private final Path saveDirectory;
    private final ObjectMapper objectMapper;

    public SaveService(Path saveDirectory) {
        this.saveDirectory = saveDirectory;
        this.objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }

    public String save(String saveId, GameContext context) {
        String normalized = normalizeSaveId(saveId);
        if (context.hasUnresolvedRoomEvent()) {
            return "Save blocked: finish the current room event before saving.";
        }
        try {
            Files.createDirectories(saveDirectory);
            objectMapper.writeValue(saveDirectory.resolve(normalized + ".json").toFile(), snapshot(context));
            saveProfileFromContext(context);
            return "Saved game: " + normalized;
        } catch (IOException ex) {
            return "Save failed: " + ex.getMessage();
        }
    }

    public String load(String saveId, GameContext context) {
        String normalized = normalizeSaveId(saveId);
        Path path = saveDirectory.resolve(normalized + ".json");
        if (!Files.exists(path)) {
            return "Save not found: " + normalized;
        }
        try {
            GameSaveData data = objectMapper.readValue(path.toFile(), GameSaveData.class);
            Room room = context.getWorldMap().getRoom(data.getCurrentRoomId());
            if (room == null) {
                return "Load failed: saved room does not exist in current world: " + data.getCurrentRoomId();
            }

            context.getPlayer().setHealth(data.getPlayerHealth());
            context.getPlayer().getInventory().replaceItems(data.getInventoryItems());
            context.getPlayer().replaceStatuses(new HashSet<>(data.getStatuses()));
            context.getWorldState().replaceFlags(data.getFlags());
            context.getWorldState().replaceCounters(data.getCounters());
            context.setCurrentRoom(room);
            context.clearActiveFinalChoices();
            context.clearActiveMiniGame();
            context.clearActiveCustomBattle();
            context.clearActiveCustomPuzzle();
            context.clearActiveRoomEvent();
            if (data.isCustomBattleActive()
                    && data.getCustomBattleEnemy() != null
                    && data.getCustomBattleEnemy().getMaxHp() > 0
                    && data.getCustomBattleEnemyHp() > 0) {
                CustomBattleState battle = new CustomBattleState(
                        data.getCustomBattleEventId(),
                        data.getCustomBattleEnemy(),
                        "",
                        List.of(),
                        List.of()
                );
                battle.damageEnemy(Math.max(0, data.getCustomBattleEnemy().getMaxHp() - data.getCustomBattleEnemyHp()));
                context.startCustomBattle(battle);
            } else {
                context.setPhase(data.getPhase() == null || data.getPhase() == zuul.state.GamePhase.MAIN_MENU
                    ? zuul.state.GamePhase.EXPLORE
                    : data.getPhase());
            }
            applyProfileToContext(context);
            return "Loaded game: " + normalized;
        } catch (IOException ex) {
            return "Load failed: " + ex.getMessage();
        }
    }

    public String listSaves() {
        List<String> saves = listSaveIds();
        if (saves.isEmpty()) {
            return "No saves found.";
        }
        return "Saves:\n- " + String.join("\n- ", saves);
    }

    public List<String> listSaveIds() {
        if (!Files.isDirectory(saveDirectory)) {
            return List.of();
        }
        try {
            return saveFiles()
                    .map(path -> path.getFileName().toString().replaceFirst("\\.json$", ""))
                    .filter(name -> !"profile".equals(name))
                    .sorted()
                    .toList();
        } catch (IOException ex) {
            return List.of();
        }
    }

    public String resetSaves() {
        if (!Files.isDirectory(saveDirectory)) {
            return "No saves to reset.";
        }
        try {
            List<Path> paths = saveFiles()
                    .filter(path -> !"profile.json".equals(path.getFileName().toString()))
                    .sorted(Comparator.reverseOrder())
                    .toList();
            for (Path path : paths) {
                Files.deleteIfExists(path);
            }
            return "All saves deleted.";
        } catch (IOException ex) {
            return "Reset failed: " + ex.getMessage();
        }
    }

    public String deleteSave(String saveId) {
        String normalized = normalizeSaveId(saveId);
        if ("profile".equals(normalized)) {
            return "Refusing to delete profile through delete save.";
        }
        try {
            return Files.deleteIfExists(saveDirectory.resolve(normalized + ".json"))
                    ? "Deleted save: " + normalized
                    : "Save not found: " + normalized;
        } catch (IOException ex) {
            return "Delete failed: " + ex.getMessage();
        }
    }

    public boolean hasSave(String saveId) {
        return Files.exists(saveDirectory.resolve(normalizeSaveId(saveId) + ".json"));
    }

    public Optional<String> latestSaveId() {
        if (!Files.isDirectory(saveDirectory)) {
            return Optional.empty();
        }
        try (Stream<Path> stream = saveFiles()) {
            return stream
                    .filter(path -> !"profile.json".equals(path.getFileName().toString()))
                    .max(Comparator.comparing(path -> path.toFile().lastModified()))
                    .map(path -> path.getFileName().toString().replaceFirst("\\.json$", ""));
        } catch (IOException ex) {
            return Optional.empty();
        }
    }

    public ProfileState loadProfile() {
        Path path = profilePath();
        if (!Files.exists(path)) {
            return new ProfileState();
        }
        try {
            return objectMapper.readValue(path.toFile(), ProfileState.class);
        } catch (IOException ex) {
            return new ProfileState();
        }
    }

    public void saveProfile(ProfileState profile) {
        try {
            Files.createDirectories(saveDirectory);
            objectMapper.writeValue(profilePath().toFile(), profile);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to save profile: " + ex.getMessage(), ex);
        }
    }

    public void applyProfileToContext(GameContext context) {
        ProfileState profile = loadProfile();
        if (profile.isCreatorModeUnlocked()) {
            context.getWorldState().setBoolean("creator_mode_unlocked", true);
        }
        if (profile.isCycleBroken()) {
            context.getWorldState().setBoolean("cycle_broken", true);
        }
    }

    public void saveProfileFromContext(GameContext context) {
        ProfileState profile = loadProfile();
        if (context.getWorldState().getBoolean("creator_mode_unlocked")) {
            profile.setCreatorModeUnlocked(true);
        }
        if (context.getWorldState().getBoolean("cycle_broken")) {
            profile.setCycleBroken(true);
        }
        saveProfile(profile);
    }

    private GameSaveData snapshot(GameContext context) {
        GameSaveData data = new GameSaveData();
        data.setPlayerName(context.getPlayer().getName());
        data.setPlayerHealth(context.getPlayer().getHealth());
        data.setInventoryItems(List.copyOf(context.getPlayer().getInventory().getItems()));
        data.setStatuses(context.getPlayer().getStatuses().stream().sorted().toList());
        data.setCurrentRoomId(context.getCurrentRoom().getId());
        data.setFlags(context.getWorldState().getFlags());
        data.setCounters(context.getWorldState().getCounters());
        data.setPhase(context.getPhase());
        if (context.hasActiveCustomBattle()) {
            data.setCustomBattleActive(true);
            data.setCustomBattleEventId(context.getActiveCustomBattle().getEventId());
            data.setCustomBattleEnemy(context.getActiveCustomBattle().getEnemy());
            data.setCustomBattleEnemyHp(context.getActiveCustomBattle().getEnemyHp());
        }
        return data;
    }

    private Path profilePath() {
        return saveDirectory.resolve("profile.json");
    }

    private Stream<Path> saveFiles() throws IOException {
        return Files.list(saveDirectory)
                .filter(path -> path.getFileName().toString().endsWith(".json"));
    }

    private String normalizeSaveId(String saveId) {
        if (saveId == null || saveId.isBlank()) {
            return "autosave";
        }
        return saveId.replaceAll("[^A-Za-z0-9_-]", "_");
    }
}
