package zuul.player;

import java.util.HashSet;
import java.util.Set;

public class Player {

    private final String name;
    private final Inventory inventory = new Inventory();
    private final Set<String> statuses = new HashSet<>();
    private int health;

    public Player(String name, int health) {
        this.name = name;
        this.health = health;
    }

    public void damage(int amount) {
        health = Math.max(0, health - amount);
    }

    public void heal(int amount) {
        health += amount;
    }

    public void addStatus(String status) {
        statuses.add(status);
    }

    public boolean hasStatus(String status) {
        return statuses.contains(status);
    }

    public void replaceStatuses(Set<String> newStatuses) {
        statuses.clear();
        statuses.addAll(newStatuses);
    }

    public String describeStatus() {
        String statusText = statuses.isEmpty() ? "none" : String.join(", ", statuses);
        return name + " HP=" + health + " Status=" + statusText;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public String getName() {
        return name;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = Math.max(0, health);
    }

    public Set<String> getStatuses() {
        return Set.copyOf(statuses);
    }

    public boolean isAlive() {
        return health > 0;
    }
}
