package zuul.item;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemRegistryTest {

    @Test
    void defaultRegistryContainsAntiCycleItems() {
        ItemRegistry registry = ItemRegistry.defaults();

        assertTrue(registry.contains("blank_dice"));
        assertTrue(registry.contains("savebreaker_key"));
        assertTrue(registry.contains("nameless_badge"));
        assertTrue(registry.contains("pure_seed"));
        assertTrue(registry.contains("throne_fragment"));
    }

    @Test
    void duplicateItemIdsAreRejected() {
        ItemRegistry registry = new ItemRegistry();
        registry.register(new Item("x", "X"));

        assertThrows(IllegalArgumentException.class, () -> registry.register(new Item("x", "Duplicate")));
    }
}
