package zuul.ending;

import org.junit.jupiter.api.Test;
import zuul.player.Player;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AntiCycleKeyItemTest {

    @Test
    void countsOnlyAntiCycleKeyItems() {
        Player player = new Player("Tester", 10);
        player.getInventory().addItem("blank_dice");
        player.getInventory().addItem("pure_seed");
        player.getInventory().addItem("soul_bell");

        assertEquals(2, new FinalChoiceProvider().countKeyItems(player));
    }
}
