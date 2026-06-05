package zuul.minigame.builtin.dice;

import zuul.minigame.api.MiniGameMessage;
import zuul.minigame.api.MiniGameResponse;
import zuul.minigame.api.MiniGameResult;
import zuul.minigame.api.MiniGameResultType;
import zuul.minigame.api.MiniGameSession;
import zuul.minigame.api.MiniGameStartRequest;
import zuul.minigame.api.MiniGameViewState;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class DiceMiniGameSession implements MiniGameSession {

    private final String sessionId;
    private final MiniGameStartRequest request;
    private final Random random;
    private int d1;
    private int d2;
    private String phase = "ready";
    private boolean finished;
    private MiniGameResult result;

    public DiceMiniGameSession(MiniGameStartRequest request) {
        this(request, new Random());
    }

    public DiceMiniGameSession(MiniGameStartRequest request, Random random) {
        this.sessionId = UUID.randomUUID().toString();
        this.request = request;
        this.random = random;
    }

    @Override
    public String getSessionId() {
        return sessionId;
    }

    @Override
    public String getMiniGameId() {
        return request.getMiniGameId();
    }

    @Override
    public String getEventId() {
        return request.getEventId();
    }

    @Override
    public String getDifficulty() {
        return request.getDifficulty();
    }

    @Override
    public MiniGameResponse start() {
        return new MiniGameResponse(
                "Two fate dice appear on the altar. Type 'roll' to roll 2D6.",
                false,
                null,
                Map.of("sessionId", sessionId, "eventId", request.getEventId())
        );
    }

    @Override
    public MiniGameResponse handleMessage(MiniGameMessage message) {
        if ("cancel".equalsIgnoreCase(message.getContent())) {
            result = new MiniGameResult(MiniGameResultType.CANCELLED, 0, Map.of());
            phase = "cancelled";
            finished = true;
            return new MiniGameResponse("You step away from the dice.", true, result, Map.of("sessionId", sessionId));
        }

        if (!"roll".equalsIgnoreCase(message.getContent())) {
            return new MiniGameResponse("Type 'roll' to cast the fate dice.", false, null, Map.of("sessionId", sessionId));
        }

        d1 = random.nextInt(6) + 1;
        d2 = random.nextInt(6) + 1;
        int total = d1 + d2;
        MiniGameResultType type = judge(total);

        result = new MiniGameResult(type, total, Map.of("d1", d1, "d2", d2, "total", total));
        phase = "result";
        finished = true;

        return new MiniGameResponse(
                "You rolled " + d1 + " and " + d2 + " for " + total + ". Result: " + type + ".",
                true,
                result,
                Map.of("sessionId", sessionId)
        );
    }

    private MiniGameResultType judge(int total) {
        if (total == 12) {
            return MiniGameResultType.GREAT_SUCCESS;
        }
        if (total >= 10) {
            return MiniGameResultType.SUCCESS;
        }
        if (total >= 7) {
            return MiniGameResultType.PARTIAL_SUCCESS;
        }
        if (total == 2) {
            return MiniGameResultType.CRITICAL_FAILURE;
        }
        return MiniGameResultType.FAILURE;
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public MiniGameViewState viewState() {
        return new MiniGameViewState(
                request.getMiniGameId(),
                request.getEventId(),
                request.getDifficulty(),
                phase,
                finished ? List.of() : List.of("roll", "cancel"),
                Map.of(
                        "dice", List.of(d1, d2),
                        "total", d1 + d2,
                        "resultType", result == null ? "" : result.getType().name()
                ),
                null
        );
    }

    @Override
    public MiniGameResult getResult() {
        return result;
    }
}
