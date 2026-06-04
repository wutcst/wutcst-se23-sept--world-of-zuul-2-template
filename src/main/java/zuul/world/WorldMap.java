package zuul.world;

import java.util.HashMap;
import java.util.Collections;
import java.util.Map;

public class WorldMap {

    private final Map<String, Room> rooms = new HashMap<>();
    private final Room startRoom;

    public WorldMap(Room startRoom) {
        this.startRoom = startRoom;
        addRoom(startRoom);
    }

    public void addRoom(Room room) {
        rooms.put(room.getId(), room);
    }

    public Room getRoom(String id) {
        return rooms.get(id);
    }

    public Room getStartRoom() {
        return startRoom;
    }

    public Map<String, Room> getRooms() {
        return Collections.unmodifiableMap(rooms);
    }
}
