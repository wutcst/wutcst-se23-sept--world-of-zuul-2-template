package zuul.item;

import zuul.player.Inventory;

import java.util.List;
import java.util.Map;

public class CraftingSystem {

    private final Map<String, CraftingRecipe> recipes = Map.of(
            "soul_bell", new CraftingRecipe("soul_bell", List.of("broken_bell", "soul_flower", "silver_thread"))
    );

    public boolean craftSoulBell(Inventory inventory) {
        return craft("soul_bell", inventory);
    }

    public boolean craft(String itemId, Inventory inventory) {
        CraftingRecipe recipe = recipes.get(itemId);
        if (recipe != null && recipe.canCraft(inventory)) {
            inventory.addItem(recipe.getResultItemId());
            return true;
        }
        return false;
    }

    public boolean hasRecipe(String itemId) {
        return recipes.containsKey(itemId);
    }

    public String missingSoulBellCategory(Inventory inventory) {
        if (!inventory.contains("broken_bell")) {
            return "form";
        }
        if (!inventory.contains("soul_flower")) {
            return "soul";
        }
        if (!inventory.contains("silver_thread")) {
            return "binding";
        }
        return null;
    }
}
