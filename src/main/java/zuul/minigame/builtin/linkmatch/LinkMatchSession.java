package zuul.minigame.builtin.linkmatch;

import zuul.minigame.api.MiniGameMessage;
import zuul.minigame.api.MiniGameResponse;
import zuul.minigame.api.MiniGameResult;
import zuul.minigame.api.MiniGameResultType;
import zuul.minigame.api.MiniGameSession;
import zuul.minigame.api.MiniGameStartRequest;
import zuul.minigame.api.MiniGameViewState;

import java.time.Clock;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Random;
import java.util.UUID;

public class LinkMatchSession implements MiniGameSession {

    private static final int DEFAULT_SIZE = 6;
    private static final int DEFAULT_DURATION_SECONDS = 90;
    private static final String[] SYMBOLS = {"a", "b", "c", "d"};
    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private final String sessionId = UUID.randomUUID().toString();
    private final MiniGameStartRequest request;
    private final Random random;
    private final Clock clock;
    private final int size;
    private final long deadlineEpochMillis;
    private Tile[][] board;
    private int matchedPairs;
    private int shuffles;
    private String phase = "playing";
    private boolean finished;
    private MiniGameResult result;

    public LinkMatchSession(MiniGameStartRequest request) {
        this(request, new Random(), Clock.systemUTC());
    }

    LinkMatchSession(MiniGameStartRequest request, Random random, Clock clock) {
        this.request = request;
        this.random = random;
        this.clock = clock;
        this.size = intParameter("size", DEFAULT_SIZE);
        int durationSeconds = intParameter("durationSeconds", DEFAULT_DURATION_SECONDS);
        this.deadlineEpochMillis = clock.millis() + durationSeconds * 1000L;
        this.board = createBoard();
        ensureAvailableMove();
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
                "Rune tiles cover the garden. Match equal runes through a path with at most two turns.",
                false,
                null,
                Map.of("sessionId", sessionId, "deadlineEpochMillis", deadlineEpochMillis)
        );
    }

    @Override
    public MiniGameResponse refresh() {
        return expireIfNeeded();
    }

    @Override
    public MiniGameResponse handleMessage(MiniGameMessage message) {
        MiniGameResponse expired = expireIfNeeded();
        if (expired != null) {
            return expired;
        }

        String content = message.getContent() == null ? "" : message.getContent().trim().toLowerCase(Locale.ROOT);
        if ("cancel".equals(content)) {
            result = new MiniGameResult(MiniGameResultType.CANCELLED, score(), resultData());
            phase = "cancelled";
            finished = true;
            return new MiniGameResponse("You leave the runes unresolved.", true, result, Map.of("sessionId", sessionId));
        }

        Coordinates coordinates = coordinatesFrom(message, content);
        if (coordinates == null && "match".equals(content)) {
            coordinates = firstAvailablePair();
        }
        if (coordinates == null) {
            return status("Choose two equal rune tiles to connect.");
        }

        if (!canMatch(coordinates.a(), coordinates.b())) {
            return status("Those runes cannot be linked through a clean path.");
        }

        Tile tile = board[coordinates.a().row()][coordinates.a().col()];
        board[coordinates.a().row()][coordinates.a().col()] = null;
        board[coordinates.b().row()][coordinates.b().col()] = null;
        matchedPairs++;

        if (isCleared()) {
            result = new MiniGameResult(MiniGameResultType.SUCCESS, score(), resultData());
            phase = "result";
            finished = true;
            return new MiniGameResponse("The last rune link fades into clean light.", true, result, Map.of("sessionId", sessionId));
        }

        ensureAvailableMove();
        return status("Linked rune " + tile.symbol().toUpperCase(Locale.ROOT) + ".");
    }

    private MiniGameResponse expireIfNeeded() {
        if (!finished && clock.millis() >= deadlineEpochMillis) {
            result = new MiniGameResult(MiniGameResultType.FAILURE, score(), resultData());
            phase = "timeout";
            finished = true;
            return new MiniGameResponse("The rune timer burns out.", true, result, Map.of("sessionId", sessionId));
        }
        return null;
    }

    private boolean canMatch(Pos a, Pos b) {
        if (!inside(a) || !inside(b) || a.equals(b)) {
            return false;
        }
        Tile first = board[a.row()][a.col()];
        Tile second = board[b.row()][b.col()];
        if (first == null || second == null || !Objects.equals(first.symbol(), second.symbol())) {
            return false;
        }
        return hasPath(a, b);
    }

    private boolean hasPath(Pos start, Pos target) {
        int expanded = size + 2;
        int[][][] bestTurns = new int[expanded][expanded][4];
        for (int r = 0; r < expanded; r++) {
            for (int c = 0; c < expanded; c++) {
                for (int d = 0; d < 4; d++) {
                    bestTurns[r][c][d] = 99;
                }
            }
        }
        Queue<Node> queue = new ArrayDeque<>();
        int sr = start.row() + 1;
        int sc = start.col() + 1;
        for (int d = 0; d < 4; d++) {
            bestTurns[sr][sc][d] = 0;
            queue.add(new Node(sr, sc, d, 0));
        }
        int tr = target.row() + 1;
        int tc = target.col() + 1;
        while (!queue.isEmpty()) {
            Node node = queue.remove();
            int nr = node.row() + DIRS[node.direction()][0];
            int nc = node.col() + DIRS[node.direction()][1];
            if (nr < 0 || nc < 0 || nr >= expanded || nc >= expanded) {
                continue;
            }
            if (isBlockedForPath(nr - 1, nc - 1, start, target)) {
                continue;
            }
            for (int d = 0; d < 4; d++) {
                int turns = node.turns() + (d == node.direction() ? 0 : 1);
                if (turns > 2 || turns >= bestTurns[nr][nc][d]) {
                    continue;
                }
                if (nr == tr && nc == tc) {
                    return true;
                }
                bestTurns[nr][nc][d] = turns;
                queue.add(new Node(nr, nc, d, turns));
            }
        }
        return false;
    }

    private boolean isBlockedForPath(int row, int col, Pos start, Pos target) {
        if (row < 0 || col < 0 || row >= size || col >= size) {
            return false;
        }
        Pos pos = new Pos(row, col);
        return !pos.equals(start) && !pos.equals(target) && board[row][col] != null;
    }

    private void ensureAvailableMove() {
        if (isCleared() || firstAvailablePair() != null) {
            return;
        }
        List<Tile> tiles = remainingTiles();
        for (int attempt = 0; attempt < 80; attempt++) {
            Collections.shuffle(tiles, random);
            refill(tiles);
            if (firstAvailablePair() != null) {
                shuffles++;
                return;
            }
        }
        forceAdjacentPair(tiles);
        shuffles++;
    }

    private void forceAdjacentPair(List<Tile> tiles) {
        refill(tiles);
        Map<String, List<Pos>> bySymbol = new HashMap<>();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                Tile tile = board[r][c];
                if (tile != null) {
                    bySymbol.computeIfAbsent(tile.symbol(), ignored -> new ArrayList<>()).add(new Pos(r, c));
                }
            }
        }
        for (List<Pos> positions : bySymbol.values()) {
            if (positions.size() >= 2) {
                swap(positions.get(1), firstNeighbor(positions.get(0)));
                return;
            }
        }
    }

    private Pos firstNeighbor(Pos pos) {
        if (pos.col() + 1 < size) {
            return new Pos(pos.row(), pos.col() + 1);
        }
        return new Pos(pos.row(), pos.col() - 1);
    }

    private void swap(Pos a, Pos b) {
        Tile temp = board[a.row()][a.col()];
        board[a.row()][a.col()] = board[b.row()][b.col()];
        board[b.row()][b.col()] = temp;
    }

    private Coordinates firstAvailablePair() {
        for (int ar = 0; ar < size; ar++) {
            for (int ac = 0; ac < size; ac++) {
                if (board[ar][ac] == null) {
                    continue;
                }
                for (int br = ar; br < size; br++) {
                    for (int bc = 0; bc < size; bc++) {
                        Pos a = new Pos(ar, ac);
                        Pos b = new Pos(br, bc);
                        if ((br > ar || bc > ac) && canMatch(a, b)) {
                            return new Coordinates(a, b);
                        }
                    }
                }
            }
        }
        return null;
    }

    private Tile[][] createBoard() {
        int tileCount = size * size;
        if (tileCount % 2 != 0) {
            throw new IllegalArgumentException("Link match board size must contain an even tile count.");
        }
        List<Tile> tiles = new ArrayList<>();
        int pairs = tileCount / 2;
        for (int pair = 0; pair < pairs; pair++) {
            String symbol = SYMBOLS[pair % SYMBOLS.length];
            tiles.add(new Tile("tile-" + pair + "-a", symbol));
            tiles.add(new Tile("tile-" + pair + "-b", symbol));
        }
        Collections.shuffle(tiles, random);
        Tile[][] created = new Tile[size][size];
        int index = 0;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                created[r][c] = tiles.get(index++);
            }
        }
        return created;
    }

    private void refill(List<Tile> tiles) {
        int index = 0;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (board[r][c] != null) {
                    board[r][c] = tiles.get(index++);
                }
            }
        }
    }

    private List<Tile> remainingTiles() {
        List<Tile> tiles = new ArrayList<>();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (board[r][c] != null) {
                    tiles.add(board[r][c]);
                }
            }
        }
        return tiles;
    }

    private Coordinates coordinatesFrom(MiniGameMessage message, String content) {
        Integer rowA = intPayload(message, "rowA");
        Integer colA = intPayload(message, "colA");
        Integer rowB = intPayload(message, "rowB");
        Integer colB = intPayload(message, "colB");
        if (rowA != null && colA != null && rowB != null && colB != null) {
            return new Coordinates(new Pos(rowA, colA), new Pos(rowB, colB));
        }
        String[] parts = content.split("\\s+");
        if (parts.length == 5 && "match".equals(parts[0])) {
            try {
                return new Coordinates(
                        new Pos(Integer.parseInt(parts[1]), Integer.parseInt(parts[2])),
                        new Pos(Integer.parseInt(parts[3]), Integer.parseInt(parts[4]))
                );
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private Integer intPayload(MiniGameMessage message, String key) {
        Object value = message.getPayload().get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String text) {
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private int intParameter(String key, int defaultValue) {
        Object value = request.getParameters().get(key);
        return value instanceof Number number ? number.intValue() : defaultValue;
    }

    private boolean isCleared() {
        return remainingTiles().isEmpty();
    }

    private boolean inside(Pos pos) {
        return pos.row() >= 0 && pos.col() >= 0 && pos.row() < size && pos.col() < size;
    }

    private int score() {
        long remaining = Math.max(0, deadlineEpochMillis - clock.millis()) / 1000L;
        return matchedPairs * 10 + (int) remaining - shuffles * 2;
    }

    private MiniGameResponse status(String text) {
        return new MiniGameResponse(text, false, null, Map.of("sessionId", sessionId, "state", viewState().state()));
    }

    private Map<String, Object> resultData() {
        return Map.of(
                "matchedPairs", matchedPairs,
                "remainingTiles", remainingTiles().size(),
                "shuffles", shuffles,
                "deadlineEpochMillis", deadlineEpochMillis
        );
    }

    private List<List<Map<String, Object>>> boardView() {
        List<List<Map<String, Object>>> rows = new ArrayList<>();
        for (int r = 0; r < size; r++) {
            List<Map<String, Object>> row = new ArrayList<>();
            for (int c = 0; c < size; c++) {
                Tile tile = board[r][c];
                row.add(tile == null
                        ? Map.of("row", r, "col", c, "empty", true)
                        : Map.of("row", r, "col", c, "id", tile.id(), "symbol", tile.symbol(), "empty", false));
            }
            rows.add(row);
        }
        return rows;
    }

    @Override
    public MiniGameViewState viewState() {
        return new MiniGameViewState(
                request.getMiniGameId(),
                request.getEventId(),
                request.getDifficulty(),
                phase,
                finished ? List.of() : List.of("match", "cancel"),
                Map.of(
                        "size", size,
                        "board", boardView(),
                        "matchedPairs", matchedPairs,
                        "remainingTiles", remainingTiles().size(),
                        "shuffles", shuffles
                ),
                deadlineEpochMillis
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

    private record Tile(String id, String symbol) {}
    private record Pos(int row, int col) {}
    private record Coordinates(Pos a, Pos b) {}
    private record Node(int row, int col, int direction, int turns) {}
}
