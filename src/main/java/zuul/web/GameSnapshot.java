package zuul.web;

import java.util.List;
import java.util.Map;

public record GameSnapshot(
        String phase,
        String locale,
        MenuView menu,
        RoomView room,
        PlayerView player,
        List<ItemView> inventory,
        List<MapNodeView> map,
        List<String> logs,
        List<String> availableActions,
        PuzzleView puzzle,
        MiniGameView miniGame,
        MiniGameOutcomeView miniGameOutcome,
        BattleView battle,
        List<ChoiceView> choices,
        EndingView ending,
        Map<String, Boolean> flags,
        Map<String, Integer> counters
) {
    public record MenuView(boolean hasSave, boolean creatorUnlocked) {}

    public record RoomView(String id, String nameKey, String descriptionKey, String assetKey,
                           List<String> exits) {}

    public record PlayerView(String name, int health, int maxHealth, List<String> statuses) {}

    public record ItemView(String id, String name, String nameKey, String assetKey) {}

    public record MapNodeView(String id, String nameKey, boolean current, boolean discovered,
                              List<String> exits) {}

    public record PuzzleView(String id, String promptKey, List<String> options) {}

    public record MiniGameView(String id, String eventId, String difficulty, String phase, List<String> actions,
                               Map<String, Object> state, Long deadlineEpochMillis) {}

    public record MiniGameOutcomeView(String id, String eventId, String difficulty, String resultType, int score,
                                      String resolutionText, Map<String, Object> details) {}

    public record BattleView(String enemyName, int enemyHealth, int enemyMaxHealth, int turn,
                             int rolledBonus, boolean defending, List<String> traits, String lastAction) {}

    public record ChoiceView(int number, String id, String labelKey) {}

    public record EndingView(String id, String titleKey, String descriptionKey, String assetKey) {}
}
