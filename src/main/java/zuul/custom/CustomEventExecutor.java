package zuul.custom;

import zuul.core.GameContext;

import java.util.List;

public class CustomEventExecutor {

    public String execute(List<CustomEventConfig> events, GameContext context) {
        if (events == null || events.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (CustomEventConfig event : events) {
            String text = execute(event, context);
            if (!text.isBlank()) {
                if (!builder.isEmpty()) {
                    builder.append("\n");
                }
                builder.append(text);
            }
        }
        return builder.toString();
    }

    public String execute(CustomEventConfig event, GameContext context) {
        if (event == null || event.getType() == null) {
            return "";
        }
        return switch (event.getType()) {
            case "story", "ending" -> event.getText() == null ? "" : event.getText();
            case "reward" -> reward(event, context);
            case "setFlag" -> setFlag(event, context);
            default -> "";
        };
    }

    private String reward(CustomEventConfig event, GameContext context) {
        String itemId = event.getItemId();
        if (itemId == null || itemId.isBlank()) {
            itemId = event.getRewardItemId();
        }
        if (itemId == null || itemId.isBlank()) {
            return "";
        }
        String rewardFlag = "custom.reward.claimed." + itemId;
        if (context.getWorldState().getBoolean(rewardFlag)) {
            return "Reward already claimed: " + itemId + ".";
        }
        context.getPlayer().getInventory().addItem(itemId);
        context.getWorldState().setBoolean(rewardFlag, true);
        return "Reward gained: " + itemId + ".";
    }

    private String setFlag(CustomEventConfig event, GameContext context) {
        if (event.getFlag() == null || event.getFlag().isBlank()) {
            return "";
        }
        boolean value = event.getValue() == null || event.getValue();
        context.getWorldState().setBoolean(event.getFlag(), value);
        return "Flag set: " + event.getFlag() + "=" + value + ".";
    }
}
