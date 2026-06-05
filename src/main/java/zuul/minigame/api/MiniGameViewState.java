package zuul.minigame.api;

import java.util.List;
import java.util.Map;

public record MiniGameViewState(
        String id,
        String eventId,
        String difficulty,
        String phase,
        List<String> actions,
        Map<String, Object> state,
        Long deadlineEpochMillis
) {}
