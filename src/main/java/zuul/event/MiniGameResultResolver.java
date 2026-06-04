package zuul.event;

import zuul.core.GameContext;
import zuul.minigame.api.MiniGameResult;

public interface MiniGameResultResolver {

    String resolve(String eventId, MiniGameResult result, GameContext context);
}
