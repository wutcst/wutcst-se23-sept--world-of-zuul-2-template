package zuul.custom;

import java.util.ArrayList;
import java.util.List;

public class CustomEventConfig {

    private String id;
    private String type;
    private String text;
    private String itemId;
    private String miniGameId;
    private String difficulty = "normal";
    private CustomEnemyConfig enemy;
    private CustomEnemyConfig boss;
    private String rewardItemId;
    private String flag;
    private Boolean value;
    private String prompt;
    private String answer;
    private List<String> answers = new ArrayList<>();
    private Boolean caseSensitive;
    private Integer maxAttempts;
    private Boolean skippable;
    private List<CustomEventConfig> onSolved = new ArrayList<>();
    private List<CustomEventConfig> onFailed = new ArrayList<>();
    private List<CustomEventConfig> onWin = new ArrayList<>();
    private List<CustomEventConfig> onLose = new ArrayList<>();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getMiniGameId() {
        return miniGameId;
    }

    public void setMiniGameId(String miniGameId) {
        this.miniGameId = miniGameId;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public CustomEnemyConfig getEnemy() {
        return enemy == null ? boss : enemy;
    }

    public void setEnemy(CustomEnemyConfig enemy) {
        this.enemy = enemy;
    }

    public CustomEnemyConfig getBoss() {
        return boss;
    }

    public void setBoss(CustomEnemyConfig boss) {
        this.boss = boss;
    }

    public String getRewardItemId() {
        return rewardItemId;
    }

    public void setRewardItemId(String rewardItemId) {
        this.rewardItemId = rewardItemId;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public Boolean getValue() {
        return value;
    }

    public void setValue(Boolean value) {
        this.value = value;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public List<String> getAnswers() {
        return answers;
    }

    public void setAnswers(List<String> answers) {
        this.answers = answers == null ? new ArrayList<>() : new ArrayList<>(answers);
    }

    public Boolean getCaseSensitive() {
        return caseSensitive;
    }

    public void setCaseSensitive(Boolean caseSensitive) {
        this.caseSensitive = caseSensitive;
    }

    public Integer getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(Integer maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public Boolean getSkippable() {
        return skippable;
    }

    public void setSkippable(Boolean skippable) {
        this.skippable = skippable;
    }

    public List<CustomEventConfig> getOnSolved() {
        return onSolved;
    }

    public void setOnSolved(List<CustomEventConfig> onSolved) {
        this.onSolved = onSolved == null ? new ArrayList<>() : new ArrayList<>(onSolved);
    }

    public List<CustomEventConfig> getOnFailed() {
        return onFailed;
    }

    public void setOnFailed(List<CustomEventConfig> onFailed) {
        this.onFailed = onFailed == null ? new ArrayList<>() : new ArrayList<>(onFailed);
    }

    public List<CustomEventConfig> getOnWin() {
        return onWin;
    }

    public void setOnWin(List<CustomEventConfig> onWin) {
        this.onWin = onWin == null ? new ArrayList<>() : new ArrayList<>(onWin);
    }

    public List<CustomEventConfig> getOnLose() {
        return onLose;
    }

    public void setOnLose(List<CustomEventConfig> onLose) {
        this.onLose = onLose == null ? new ArrayList<>() : new ArrayList<>(onLose);
    }
}
