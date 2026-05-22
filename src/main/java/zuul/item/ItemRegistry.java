package zuul.item;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class ItemRegistry {

    private final Map<String, Item> items = new HashMap<>();

    public void register(Item item) {
        if (items.containsKey(item.getId())) {
            throw new IllegalArgumentException("Duplicate item id: " + item.getId());
        }
        items.put(item.getId(), item);
    }

    public boolean contains(String itemId) {
        return items.containsKey(itemId);
    }

    public Item get(String itemId) {
        Item item = items.get(itemId);
        if (item == null) {
            throw new IllegalArgumentException("Unknown item id: " + itemId);
        }
        return item;
    }

    public Collection<Item> allItems() {
        return items.values();
    }

    public static ItemRegistry defaults() {
        ItemRegistry registry = new ItemRegistry();
        registry.register(new Item("blank_dice", "Blank Dice"));
        registry.register(new Item("savebreaker_key", "Savebreaker Key"));
        registry.register(new Item("nameless_badge", "Nameless Badge"));
        registry.register(new Item("pure_seed", "Pure Seed"));
        registry.register(new Item("throne_fragment", "Throne Fragment"));
        registry.register(new Item("soul_bell", "Soul Bell"));
        registry.register(new Item("broken_bell", "Broken Bell"));
        registry.register(new Item("soul_flower", "Soul Flower"));
        registry.register(new Item("silver_thread", "Silver Thread"));
        registry.register(new Item("mirror_shard", "Mirror Shard"));
        registry.register(new Item("glass_fragment", "Glass Fragment"));
        registry.register(new Item("purified_ash", "Purified Ash"));
        registry.register(new Item("withered_flower", "Withered Flower"));
        registry.register(new Item("library_note", "Library Note"));
        registry.register(new Item("rune_clue", "Rune Clue"));
        registry.register(new Item("formula_note", "Formula Note"));
        registry.register(new Item("boss_truth", "Boss Truth"));
        registry.register(new Item("legacy_sigil", "Legacy Sigil"));
        registry.register(new Item("forest_seed", "Forest Seed"));
        return registry;
    }
}
