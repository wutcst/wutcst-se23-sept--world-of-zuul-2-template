package zuul.item;

import zuul.player.Inventory;

import java.util.List;

public class CraftingRecipe {

    private final String resultItemId;
    private final List<String> ingredients;

    public CraftingRecipe(String resultItemId, List<String> ingredients) {
        this.resultItemId = resultItemId;
        this.ingredients = List.copyOf(ingredients);
    }

    public String getResultItemId() {
        return resultItemId;
    }

    public List<String> getIngredients() {
        return ingredients;
    }

    public boolean canCraft(Inventory inventory) {
        return ingredients.stream().allMatch(inventory::contains);
    }
}
