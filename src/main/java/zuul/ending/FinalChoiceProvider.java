package zuul.ending;

import zuul.player.Player;

import java.util.ArrayList;
import java.util.List;

public class FinalChoiceProvider {

    public static final List<String> KEY_ITEMS = List.of(
            "blank_dice",
            "savebreaker_key",
            "nameless_badge",
            "pure_seed",
            "throne_fragment"
    );

    public List<FinalChoice> getAvailableChoices(Player player) {
        int count = countKeyItems(player);
        List<FinalChoiceType> types = new ArrayList<>();
        types.add(FinalChoiceType.SIT_ON_THRONE);
        if (count >= 1) {
            types.add(FinalChoiceType.QUESTION_CORE);
        }
        if (count >= 2) {
            types.add(FinalChoiceType.REFUSE_THRONE);
        }
        if (count >= 3) {
            types.add(FinalChoiceType.BREAK_CORE);
        }
        if (count >= 4) {
            types.add(FinalChoiceType.CALL_UNCERTAIN_SELF);
        }
        if (count >= KEY_ITEMS.size()) {
            types.add(FinalChoiceType.WRITE_OWN_CHAPTER);
        }

        List<FinalChoice> choices = new ArrayList<>();
        for (int i = 0; i < types.size(); i++) {
            choices.add(new FinalChoice(i + 1, types.get(i)));
        }
        return choices;
    }

    public int countKeyItems(Player player) {
        int count = 0;
        for (String itemId : KEY_ITEMS) {
            if (player.getInventory().contains(itemId)) {
                count++;
            }
        }
        return count;
    }
}
