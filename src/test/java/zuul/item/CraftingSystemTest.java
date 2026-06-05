package zuul.item;

import org.junit.jupiter.api.Test;
import zuul.player.Inventory;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CraftingSystemTest {

    @Test
    void craftsSoulBellFromFormSoulAndBinding() {
        Inventory inventory = new Inventory();
        inventory.addItem("broken_bell");
        inventory.addItem("soul_flower");
        inventory.addItem("silver_thread");

        CraftingSystem craftingSystem = new CraftingSystem();

        assertNull(craftingSystem.missingSoulBellCategory(inventory));
        assertTrue(craftingSystem.craftSoulBell(inventory));
        assertTrue(inventory.contains("soul_bell"));
    }
}
