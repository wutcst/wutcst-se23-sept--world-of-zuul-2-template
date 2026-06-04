package zuul.world;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Room {

    private final String id;
    private final String name;
    private final String description;
    private String solvedDescription;
    private final Map<Direction, Room> exits = new EnumMap<>(Direction.class);
    private String eventId;
    private String puzzleId;

    public Room(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public void setExit(Direction direction, Room room) {
        exits.put(direction, room);
    }

    public Room getExit(Direction direction) {
        return exits.get(direction);
    }

    public String describe() {
        String exitText = exits.keySet().stream()
                .map(direction -> direction.name().toLowerCase())
                .sorted()
                .collect(Collectors.joining(", "));
        return name + "\n" + description + "\nExits: " + exitText;
    }

    public String describe(boolean puzzleSolved) {
        String text = getDescription(puzzleSolved);
        String exitText = exits.keySet().stream()
                .map(direction -> direction.name().toLowerCase())
                .sorted()
                .collect(Collectors.joining(", "));
        return name + "\n" + text + "\nExits: " + exitText;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription(boolean puzzleSolved) {
        return puzzleSolved && solvedDescription != null ? solvedDescription : description;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getPuzzleId() {
        return puzzleId;
    }

    public void setPuzzleId(String puzzleId) {
        this.puzzleId = puzzleId;
    }

    public void setSolvedDescription(String solvedDescription) {
        this.solvedDescription = solvedDescription;
    }

    public Set<Direction> getAvailableDirections() {
        return exits.keySet();
    }
}
