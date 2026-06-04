package zuul.custom;

import java.util.ArrayList;
import java.util.List;

public class LegacyBossConfig {

    private String source = "legacy_boss";
    private String name;
    private int maxHp;
    private int attack;
    private int defense;
    private int diceBonus;
    private List<String> traits = new ArrayList<>();
    private List<String> inheritedItems = new ArrayList<>();

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }

    public int getAttack() {
        return attack;
    }

    public void setAttack(int attack) {
        this.attack = attack;
    }

    public int getDefense() {
        return defense;
    }

    public void setDefense(int defense) {
        this.defense = defense;
    }

    public int getDiceBonus() {
        return diceBonus;
    }

    public void setDiceBonus(int diceBonus) {
        this.diceBonus = diceBonus;
    }

    public List<String> getTraits() {
        return traits;
    }

    public void setTraits(List<String> traits) {
        this.traits = traits;
    }

    public List<String> getInheritedItems() {
        return inheritedItems;
    }

    public void setInheritedItems(List<String> inheritedItems) {
        this.inheritedItems = inheritedItems;
    }
}
