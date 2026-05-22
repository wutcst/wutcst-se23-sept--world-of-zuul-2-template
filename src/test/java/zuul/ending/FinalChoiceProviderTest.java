package zuul.ending;

import org.junit.jupiter.api.Test;
import zuul.player.Player;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FinalChoiceProviderTest {

    @Test
    void zeroKeyItemsOnlyAllowsThrone() {
        List<FinalChoice> choices = new FinalChoiceProvider().getAvailableChoices(new Player("Tester", 10));

        assertEquals(1, choices.size());
        assertEquals(FinalChoiceType.SIT_ON_THRONE, choices.getFirst().getType());
    }

    @Test
    void fiveKeyItemsUnlockWriteOwnChapter() {
        Player player = new Player("Tester", 10);
        FinalChoiceProvider.KEY_ITEMS.forEach(item -> player.getInventory().addItem(item));

        List<FinalChoice> choices = new FinalChoiceProvider().getAvailableChoices(player);

        assertEquals(6, choices.size());
        assertEquals(FinalChoiceType.WRITE_OWN_CHAPTER, choices.getLast().getType());
    }
}
