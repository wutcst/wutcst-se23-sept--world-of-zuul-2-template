package zuul.player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Inventory {

    private final List<String> items = new ArrayList<>();

    public void addItem(String itemId) {
        if (!items.contains(itemId)) {
            items.add(itemId);
        }
    }

    public boolean contains(String itemId) {
        return items.contains(itemId);
    }

    public List<String> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void replaceItems(List<String> newItems) {
        items.clear();
        for (String item : newItems) {
            addItem(item);
        }
    }

    public String describe() {
        if (items.isEmpty()) {
            return "Inventory is empty.";
        }
        return "Inventory: " + String.join(", ", items);
    }
}
