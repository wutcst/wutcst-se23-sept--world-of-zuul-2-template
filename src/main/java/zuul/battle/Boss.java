package zuul.battle;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class Boss {

    private final String name;
    private int health;
    private final Map<String, BossTrait> traits = new LinkedHashMap<>();

    public Boss(String name, int health) {
        this.name = name;
        this.health = health;
    }

    public void addTrait(BossTrait trait) {
        traits.put(trait.getId(), trait);
    }

    public void removeTrait(String traitId) {
        traits.remove(traitId);
    }

    public boolean hasTrait(String traitId) {
        return traits.containsKey(traitId);
    }

    public int traitCount() {
        return traits.size();
    }

    public String describeTraits() {
        if (traits.isEmpty()) {
            return "no active traits";
        }
        return traits.values().stream().map(BossTrait::getId).collect(Collectors.joining(", "));
    }

    public Collection<BossTrait> getTraits() {
        return traits.values();
    }

    public String getName() {
        return name;
    }

    public int getHealth() {
        return health;
    }

    public void damage(int amount) {
        health = Math.max(0, health - Math.max(0, amount));
    }

    public boolean isAlive() {
        return health > 0;
    }
}
