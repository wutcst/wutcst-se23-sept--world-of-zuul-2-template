package zuul.minigame.builtin.linkmatch;

import zuul.minigame.api.MiniGameMessage;
import zuul.minigame.api.MiniGameResponse;
import zuul.minigame.api.MiniGameResult;
import zuul.minigame.api.MiniGameResultType;
import zuul.minigame.api.MiniGameSession;
import zuul.minigame.api.MiniGameStartRequest;

import java.util.Map;
import java.util.UUID;

public class LinkMatchSession implements MiniGameSession {

    private final String sessionId = UUID.randomUUID().toString();
    private final int requiredPairs;
    private int matchedPairs;
    private int mistakes;
    private boolean finished;
    private MiniGameResult result;

    public LinkMatchSession(MiniGameStartRequest request) {
        Object pairs = request.getParameters().get("pairs");
        this.requiredPairs = pairs instanceof Number number ? number.intValue() : 3;
    }

    @Override
    public String getSessionId() {
        return sessionId;
    }

    @Override
    public MiniGameResponse start() {
        return new MiniGameResponse(
                "Garden runes pulse in pairs. Type 'match' to connect a safe pair. Three mistakes corrupt the garden.",
                false,
                null,
                Map.of("sessionId", sessionId)
        );
    }

    @Override
    public MiniGameResponse handleMessage(MiniGameMessage message) {
        if ("cancel".equalsIgnoreCase(message.getContent())) {
            return finish(MiniGameResultType.CANCELLED, "You leave the runes unresolved.");
        }

        if (!"match".equalsIgnoreCase(message.getContent())) {
            mistakes++;
            if (mistakes >= 3) {
                return finish(MiniGameResultType.FAILURE, "Too many false links awaken the thorns.");
            }
            return new MiniGameResponse(
                    "That link fizzles. Mistakes: " + mistakes + "/3. Type 'match' to connect a safe pair.",
                    false,
                    null,
                    Map.of("sessionId", sessionId, "mistakes", mistakes)
            );
        }

        matchedPairs++;
        if (matchedPairs >= requiredPairs) {
            MiniGameResultType type = mistakes == 0 ? MiniGameResultType.GREAT_SUCCESS : MiniGameResultType.SUCCESS;
            return finish(type, "The final rune pair clicks into place.");
        }

        return new MiniGameResponse(
                "Matched pairs: " + matchedPairs + "/" + requiredPairs + ".",
                false,
                null,
                Map.of("sessionId", sessionId, "matchedPairs", matchedPairs)
        );
    }

    private MiniGameResponse finish(MiniGameResultType type, String text) {
        int score = matchedPairs * 10 - mistakes * 3;
        result = new MiniGameResult(type, score, Map.of("matchedPairs", matchedPairs, "mistakes", mistakes));
        finished = true;
        return new MiniGameResponse(text + " Result: " + type + ".", true, result, Map.of("sessionId", sessionId));
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public MiniGameResult getResult() {
        return result;
    }
}
