package zuul.custom;

import java.util.ArrayList;
import java.util.List;

public class CustomBattleState {

    private final String eventId;
    private CustomEnemyConfig enemy;
    private int enemyHp;
    private int turnNumber = 1;
    private int rolledBonus;
    private boolean defending;
    private String lastAction = "";
    private final String rewardItemId;
    private final List<CustomEventConfig> onWin;
    private final List<CustomEventConfig> onLose;
    private final List<CustomEnemyConfig> gauntletQueue = new ArrayList<>();

    public CustomBattleState(String eventId, CustomEnemyConfig enemy, String rewardItemId,
                             List<CustomEventConfig> onWin, List<CustomEventConfig> onLose) {
        this.eventId = eventId;
        this.enemy = enemy;
        this.enemyHp = enemy.getMaxHp();
        this.rewardItemId = rewardItemId;
        this.onWin = onWin == null ? List.of() : List.copyOf(onWin);
        this.onLose = onLose == null ? List.of() : List.copyOf(onLose);
    }

    public String getEventId() {
        return eventId;
    }

    public CustomEnemyConfig getEnemy() {
        return enemy;
    }

    public int getEnemyHp() {
        return enemyHp;
    }

    public void damageEnemy(int amount) {
        enemyHp = Math.max(0, enemyHp - Math.max(0, amount));
    }

    public int getTurnNumber() {
        return turnNumber;
    }

    public void nextTurn() {
        turnNumber++;
        rolledBonus = 0;
        defending = false;
    }

    public int getRolledBonus() {
        return rolledBonus;
    }

    public void setRolledBonus(int rolledBonus) {
        this.rolledBonus = rolledBonus;
    }

    public boolean isDefending() {
        return defending;
    }

    public void setDefending(boolean defending) {
        this.defending = defending;
    }

    public String getLastAction() {
        return lastAction;
    }

    public void setLastAction(String lastAction) {
        this.lastAction = lastAction == null ? "" : lastAction;
    }

    public String getRewardItemId() {
        return rewardItemId;
    }

    public List<CustomEventConfig> getOnWin() {
        return onWin;
    }

    public List<CustomEventConfig> getOnLose() {
        return onLose;
    }

    public List<CustomEnemyConfig> getGauntletQueue() {
        return gauntletQueue;
    }

    public boolean startNextGauntletBattle() {
        if (gauntletQueue.isEmpty()) {
            return false;
        }
        enemy = gauntletQueue.remove(0);
        enemyHp = enemy.getMaxHp();
        turnNumber = 1;
        rolledBonus = 0;
        defending = false;
        lastAction = "";
        return true;
    }
}
