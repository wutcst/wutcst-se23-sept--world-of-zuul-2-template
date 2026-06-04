package zuul.event;

import zuul.core.GameContext;
import zuul.minigame.api.MiniGameResult;
import zuul.minigame.api.MiniGameResultType;

public class DefaultMiniGameResultResolver implements MiniGameResultResolver {

    @Override
    public String resolve(String eventId, MiniGameResult result, GameContext context) {
        if (result == null) {
            return "The event ends without a result.";
        }

        return switch (eventId) {
            case "mirror_room_event" -> resolveMirrorRoom(result, context);
            case "altar_dice_event" -> resolveAltarDice(result, context);
            case "garden_link_event" -> resolveGarden(result, context);
            default -> "The world records the result: " + result.getType() + ".";
        };
    }

    private String resolveMirrorRoom(MiniGameResult result, GameContext context) {
        if (result.getType() == MiniGameResultType.GREAT_SUCCESS) {
            context.getWorldState().setBoolean("mirror_success", true);
            context.getWorldState().setBoolean("boss_mirror_weakened", true);
            context.getPlayer().getInventory().addItem("mirror_shard");
            context.getPlayer().getInventory().addItem("silver_thread");
            context.getPlayer().getInventory().addItem("savebreaker_key");
            return "The mirror yields a mirror_shard, silver_thread, and savebreaker_key. Zuul's mirror counter weakens.";
        }

        if (result.getType() == MiniGameResultType.SUCCESS || result.getType() == MiniGameResultType.PARTIAL_SUCCESS) {
            context.getWorldState().setBoolean("mirror_success", true);
            context.getPlayer().getInventory().addItem("glass_fragment");
            return "The mirror calms. You gain a glass_fragment.";
        }

        context.getWorldState().setBoolean("mirror_failed", true);
        context.getPlayer().damage(3);
        return "The mirror bites back. You lose 3 HP.";
    }

    private String resolveAltarDice(MiniGameResult result, GameContext context) {
        if (result.getType() == MiniGameResultType.GREAT_SUCCESS || result.getType() == MiniGameResultType.SUCCESS) {
            context.getWorldState().setBoolean("altar_purified", true);
            context.getWorldState().setBoolean("order_shard", true);
            context.getWorldState().setBoolean("boss_dice_weakened", true);
            context.getPlayer().getInventory().addItem("purified_ash");
            return "The altar is purified. Order Shard obtained. Zuul's dice distortion weakens.";
        }

        if (result.getType() == MiniGameResultType.PARTIAL_SUCCESS) {
            context.getWorldState().setBoolean("order_shard", true);
            context.getPlayer().addStatus("minor_curse");
            return "The altar grants the Order Shard, but the unstable dice leave a minor curse.";
        }

        if (result.getType() == MiniGameResultType.CRITICAL_FAILURE) {
            context.getWorldState().setBoolean("altar_corrupted", true);
            context.getWorldState().setBoolean("boss_empowered", true);
            context.getPlayer().addStatus("curse");
            return "The altar corrupts your shadow. Status gained: curse.";
        }

        context.getWorldState().setBoolean("boss_empowered", true);
        context.getPlayer().damage(2);
        return "The altar remains unstable. You lose 2 HP.";
    }

    private String resolveGarden(MiniGameResult result, GameContext context) {
        if (result.getType() == MiniGameResultType.GREAT_SUCCESS || result.getType() == MiniGameResultType.SUCCESS) {
            context.getWorldState().setBoolean("garden_restored", true);
            context.getWorldState().setBoolean("soul_shard", true);
            context.getWorldState().setBoolean("boss_armor_weakened", true);
            context.getPlayer().getInventory().addItem("soul_flower");
            if (result.getType() == MiniGameResultType.GREAT_SUCCESS) {
                context.getPlayer().getInventory().addItem("pure_seed");
                context.getWorldState().setBoolean("hidden_fate_ready", true);
                return "The garden breathes again. You gain soul_flower and pure_seed. Hidden fate stirs.";
            }
            return "The garden breathes again. Soul Shard and soul_flower obtained.";
        }

        context.getWorldState().setBoolean("garden_corrupted", true);
        context.getPlayer().getInventory().addItem("withered_flower");
        context.getPlayer().damage(2);
        return "The thorns remember your mistake. You gain withered_flower and lose 2 HP.";
    }
}
