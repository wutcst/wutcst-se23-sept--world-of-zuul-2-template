package zuul.minigame.builtin.point;

import zuul.minigame.api.MiniGameMessage;
import zuul.minigame.api.MiniGameResponse;
import zuul.minigame.api.MiniGameResult;
import zuul.minigame.api.MiniGameResultType;
import zuul.minigame.api.MiniGameSession;
import zuul.minigame.api.MiniGameStartRequest;

import java.util.Map;
import java.util.UUID;

public class PointMiniGameSession implements MiniGameSession {

    private final String sessionId = UUID.randomUUID().toString();
    private final int targetPoint;
    private final int maxRound;
    private int round;
    private int total;
    private boolean finished;
    private MiniGameResult result;

    public PointMiniGameSession(MiniGameStartRequest request) {
        this.targetPoint = getIntParameter(request, "targetPoint", 21);
        this.maxRound = getIntParameter(request, "maxRound", 5);
    }

    @Override
    public String getSessionId() {
        return sessionId;
    }

    @Override
    public MiniGameResponse start() {
        return new MiniGameResponse(
                "Mirror points shimmer. Enter a number from 1 to 6 each round. Reach " + targetPoint
                        + " in " + maxRound + " rounds without going over.",
                false,
                null,
                Map.of("sessionId", sessionId)
        );
    }

    @Override
    public MiniGameResponse handleMessage(MiniGameMessage message) {
        if ("cancel".equalsIgnoreCase(message.getContent())) {
            return finish(MiniGameResultType.CANCELLED, "You break eye contact with the mirror.");
        }

        int value;
        try {
            value = Integer.parseInt(message.getContent().trim());
        } catch (NumberFormatException ex) {
            return new MiniGameResponse("Enter a number from 1 to 6.", false, null, Map.of("sessionId", sessionId));
        }

        if (value < 1 || value > 6) {
            return new MiniGameResponse("The mirror accepts only numbers from 1 to 6.", false, null, Map.of("sessionId", sessionId));
        }

        round++;
        total += value;

        if (total > targetPoint) {
            return finish(MiniGameResultType.FAILURE, "The mirror cracks. Total " + total + " exceeds " + targetPoint + ".");
        }

        if (total == targetPoint) {
            MiniGameResultType type = round <= 4 ? MiniGameResultType.GREAT_SUCCESS : MiniGameResultType.SUCCESS;
            return finish(type, "The mirror locks into perfect symmetry at " + total + ".");
        }

        if (round >= maxRound) {
            MiniGameResultType type = targetPoint - total <= 2 ? MiniGameResultType.PARTIAL_SUCCESS : MiniGameResultType.FAILURE;
            return finish(type, "Time runs out at " + total + "/" + targetPoint + ".");
        }

        return new MiniGameResponse(
                "Current total: " + total + "/" + targetPoint + ". Round " + (round + 1) + " of " + maxRound + ".",
                false,
                null,
                Map.of("sessionId", sessionId, "total", total)
        );
    }

    private MiniGameResponse finish(MiniGameResultType type, String text) {
        result = new MiniGameResult(type, total, Map.of("total", total, "targetPoint", targetPoint, "round", round));
        finished = true;
        return new MiniGameResponse(text + " Result: " + type + ".", true, result, Map.of("sessionId", sessionId));
    }

    private int getIntParameter(MiniGameStartRequest request, String key, int defaultValue) {
        Object value = request.getParameters().get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        return defaultValue;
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
