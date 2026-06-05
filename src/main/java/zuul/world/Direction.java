package zuul.world;

import java.util.Locale;
import java.util.Optional;

public enum Direction {
    NORTH,
    SOUTH,
    EAST,
    WEST,
    UP,
    DOWN;

    public static Optional<Direction> fromText(String text) {
        if (text == null) {
            return Optional.empty();
        }

        return switch (text.trim().toLowerCase(Locale.ROOT)) {
            case "north", "n", "北" -> Optional.of(NORTH);
            case "south", "s", "南" -> Optional.of(SOUTH);
            case "east", "e", "东" -> Optional.of(EAST);
            case "west", "w", "西" -> Optional.of(WEST);
            case "up", "u", "上" -> Optional.of(UP);
            case "down", "d", "下" -> Optional.of(DOWN);
            default -> Optional.empty();
        };
    }
}
