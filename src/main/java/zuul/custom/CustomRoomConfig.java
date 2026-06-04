package zuul.custom;

import java.util.HashMap;
import java.util.Map;

public class CustomRoomConfig {

    private String roomId;
    private String name;
    private String description;
    private Map<String, String> exits = new HashMap<>();
    private CustomEventConfig event;

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Map<String, String> getExits() {
        return exits;
    }

    public void setExits(Map<String, String> exits) {
        this.exits = exits;
    }

    public CustomEventConfig getEvent() {
        return event;
    }

    public void setEvent(CustomEventConfig event) {
        this.event = event;
    }
}
