package zuul.minigame.builtin.point;

import zuul.minigame.api.MiniGameMessage;
import zuul.minigame.api.MiniGameResponse;
import zuul.minigame.api.MiniGameResult;
import zuul.minigame.api.MiniGameResultType;
import zuul.minigame.api.MiniGameSession;
import zuul.minigame.api.MiniGameStartRequest;
import zuul.minigame.api.MiniGameViewState;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class PointMiniGameSession implements MiniGameSession {

    private final String sessionId = UUID.randomUUID().toString();
    private final MiniGameStartRequest request;
    private final Random random;
    private final int[] playerDice = new int[3];
    private final int[] mirrorDice = new int[3];
    private final boolean[] locked = new boolean[3];
    private final int maxRerolls;
    private int rerollsRemaining;
    private String phase = "rolling";
    private boolean finished;
    private MiniGameResult result;

    public PointMiniGameSession(MiniGameStartRequest request) {
        this(request, new Random());
    }

    PointMiniGameSession(MiniGameStartRequest request, Random random) {
        this.request = request;
        this.random = random;
        this.maxRerolls = switch (difficulty()) {
            case "easy" -> 3;
            case "hard" -> 1;
            default -> 2;
        };
        this.rerollsRemaining = maxRerolls;
        rollAll(playerDice);
        rollAll(mirrorDice);
        mirrorStrategy();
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
                "Mirror points are cast. Use 'lock 1', 'reroll', 'stand', or 'cancel'.",
                false,
                null,
                Map.of("sessionId", sessionId)
        );
    }

    @Override
    public MiniGameResponse handleMessage(MiniGameMessage message) {
        String content = message.getContent() == null ? "" : message.getContent().trim().toLowerCase(Locale.ROOT);
        if ("cancel".equals(content)) {
            result = new MiniGameResult(MiniGameResultType.CANCELLED, 0, resultData());
            phase = "cancelled";
            finished = true;
            return new MiniGameResponse("You break eye contact with the mirror.", true, result, Map.of("sessionId", sessionId));
        }
        if ("stand".equals(content) || "finish".equals(content)) {
            return finish();
        }
        if (content.startsWith("lock") || "toggleLock".equals(content)) {
            Integer index = indexFrom(message, content);
            if (index == null || index < 0 || index >= locked.length) {
                return status("Choose a die to lock: 1, 2, or 3.");
            }
            locked[index] = !locked[index];
            return status("Die " + (index + 1) + (locked[index] ? " locks into the mirror." : " is released."));
        }
        if ("reroll".equals(content) || "roll".equals(content)) {
            if (rerollsRemaining <= 0) {
                return status("No rerolls remain. Stand to judge the mirror.");
            }
            for (int i = 0; i < playerDice.length; i++) {
                if (!locked[i]) {
                    playerDice[i] = rollDie();
                }
            }
            rerollsRemaining--;
            mirrorStrategy();
            return status("The unlocked dice tumble again.");
        }
        return status("Use lock, reroll, stand, or cancel.");
    }

    private MiniGameResponse finish() {
        int lead = playerTotal() - mirrorTotal();
        MiniGameResultType type;
        if (lead >= 4) {
            type = MiniGameResultType.GREAT_SUCCESS;
        } else if (lead >= 1) {
            type = MiniGameResultType.SUCCESS;
        } else if (lead == 0) {
            type = MiniGameResultType.PARTIAL_SUCCESS;
        } else {
            type = MiniGameResultType.FAILURE;
        }
        result = new MiniGameResult(type, playerTotal(), resultData());
        phase = "result";
        finished = true;
        return new MiniGameResponse(
                "Your points: " + playerTotal() + ". Mirror points: " + mirrorTotal() + ". Result: " + type + ".",
                true,
                result,
                Map.of("sessionId", sessionId)
        );
    }

    private MiniGameResponse status(String text) {
        return new MiniGameResponse(text, false, null, Map.of("sessionId", sessionId, "state", viewState().state()));
    }

    private Integer indexFrom(MiniGameMessage message, String content) {
        Object index = message.getPayload().get("index");
        if (index instanceof Number number) {
            return number.intValue();
        }
        String[] parts = content.split("\\s+");
        if (parts.length > 1) {
            try {
                return Integer.parseInt(parts[1]) - 1;
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private void mirrorStrategy() {
        if ("easy".equals(difficulty())) {
            return;
        }
        int improvements = "hard".equals(difficulty()) ? 3 : 1;
        for (int i = 0; i < improvements; i++) {
            int lowest = lowestMirrorDieIndex();
            if (mirrorDice[lowest] < ("hard".equals(difficulty()) ? 5 : 4)) {
                mirrorDice[lowest] = Math.max(mirrorDice[lowest], rollDie());
            }
        }
    }

    private int lowestMirrorDieIndex() {
        int lowest = 0;
        for (int i = 1; i < mirrorDice.length; i++) {
            if (mirrorDice[i] < mirrorDice[lowest]) {
                lowest = i;
            }
        }
        return lowest;
    }

    private void rollAll(int[] dice) {
        for (int i = 0; i < dice.length; i++) {
            dice[i] = rollDie();
        }
    }

    private int rollDie() {
        return random.nextInt(6) + 1;
    }

    private int playerTotal() {
        return Arrays.stream(playerDice).sum();
    }

    private int mirrorTotal() {
        return Arrays.stream(mirrorDice).sum();
    }

    private Map<String, Object> resultData() {
        int lead = playerTotal() - mirrorTotal();
        return Map.of(
                "playerDice", diceList(playerDice),
                "mirrorDice", diceList(mirrorDice),
                "locked", List.of(locked[0], locked[1], locked[2]),
                "playerTotal", playerTotal(),
                "mirrorTotal", mirrorTotal(),
                "lead", lead,
                "rerollsRemaining", rerollsRemaining,
                "maxRerolls", maxRerolls
        );
    }

    private List<Integer> diceList(int[] dice) {
        List<Integer> values = new ArrayList<>();
        for (int value : dice) {
            values.add(value);
        }
        return values;
    }

    private String difficulty() {
        return request.getDifficulty() == null ? "normal" : request.getDifficulty().toLowerCase(Locale.ROOT);
    }

    @Override
    public MiniGameViewState viewState() {
        List<String> actions = finished ? List.of() : List.of("lock", "reroll", "stand", "cancel");
        return new MiniGameViewState(
                request.getMiniGameId(),
                request.getEventId(),
                request.getDifficulty(),
                phase,
                actions,
                resultData(),
                null
        );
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
