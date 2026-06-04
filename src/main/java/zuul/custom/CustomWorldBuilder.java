package zuul.custom;

import zuul.world.Direction;
import zuul.world.Room;
import zuul.world.WorldMap;

import java.util.HashMap;
import java.util.Map;

public class CustomWorldBuilder {

    public WorldMap build(CustomChapterConfig config) {
        Map<String, Room> rooms = new HashMap<>();
        for (CustomRoomConfig roomConfig : config.getRooms()) {
            Room room = new Room(roomConfig.getRoomId(), roomConfig.getName(), roomConfig.getDescription());
            if (roomConfig.getEvent() != null) {
                room.setEventId(eventId(config, roomConfig));
            }
            rooms.put(roomConfig.getRoomId(), room);
        }

        for (CustomRoomConfig roomConfig : config.getRooms()) {
            Room room = rooms.get(roomConfig.getRoomId());
            if (roomConfig.getExits() == null) {
                continue;
            }
            roomConfig.getExits().forEach((directionText, targetId) ->
                    Direction.fromText(directionText).ifPresent(direction -> room.setExit(direction, rooms.get(targetId))));
        }

        WorldMap worldMap = new WorldMap(rooms.get(config.getStartRoomId()));
        rooms.values().forEach(worldMap::addRoom);
        return worldMap;
    }

    public String eventId(CustomChapterConfig config, CustomRoomConfig roomConfig) {
        return "custom." + config.getChapterId() + "." + roomConfig.getRoomId();
    }
}
