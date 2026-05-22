package zuul.save;

import zuul.state.GamePhase;
import zuul.custom.CustomEnemyConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameSaveData {

    private int schemaVersion = 1;
    private String playerName;
    private int playerHealth;
    private List<String> inventoryItems = new ArrayList<>();
    private List<String> statuses = new ArrayList<>();
    private String currentRoomId;
    private Map<String, Boolean> flags = new HashMap<>();
    private Map<String, Integer> counters = new HashMap<>();
    private GamePhase phase = GamePhase.EXPLORE;
    private boolean customBattleActive;
    private String customBattleEventId;
    private CustomEnemyConfig customBattleEnemy;
    private int customBattleEnemyHp;

    public int getSchemaVersion() {
        return schemaVersion;
    }

    public void setSchemaVersion(int schemaVersion) {
        this.schemaVersion = schemaVersion;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getPlayerHealth() {
        return playerHealth;
    }

    public void setPlayerHealth(int playerHealth) {
        this.playerHealth = playerHealth;
    }

    public List<String> getInventoryItems() {
        return inventoryItems;
    }

    public void setInventoryItems(List<String> inventoryItems) {
        this.inventoryItems = inventoryItems;
    }

    public List<String> getStatuses() {
        return statuses;
    }

    public void setStatuses(List<String> statuses) {
        this.statuses = statuses;
    }

    public String getCurrentRoomId() {
        return currentRoomId;
    }

    public void setCurrentRoomId(String currentRoomId) {
        this.currentRoomId = currentRoomId;
    }

    public Map<String, Boolean> getFlags() {
        return flags;
    }

    public void setFlags(Map<String, Boolean> flags) {
        this.flags = flags;
    }

    public Map<String, Integer> getCounters() {
        return counters;
    }

    public void setCounters(Map<String, Integer> counters) {
        this.counters = counters;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    public boolean isCustomBattleActive() {
        return customBattleActive;
    }

    public void setCustomBattleActive(boolean customBattleActive) {
        this.customBattleActive = customBattleActive;
    }

    public String getCustomBattleEventId() {
        return customBattleEventId;
    }

    public void setCustomBattleEventId(String customBattleEventId) {
        this.customBattleEventId = customBattleEventId;
    }

    public CustomEnemyConfig getCustomBattleEnemy() {
        return customBattleEnemy;
    }

    public void setCustomBattleEnemy(CustomEnemyConfig customBattleEnemy) {
        this.customBattleEnemy = customBattleEnemy;
    }

    public int getCustomBattleEnemyHp() {
        return customBattleEnemyHp;
    }

    public void setCustomBattleEnemyHp(int customBattleEnemyHp) {
        this.customBattleEnemyHp = customBattleEnemyHp;
    }
}
