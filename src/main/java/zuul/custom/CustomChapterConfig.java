package zuul.custom;

import java.util.ArrayList;
import java.util.List;

public class CustomChapterConfig {

    private String chapterId;
    private String title;
    private String author;
    private String startRoomId;
    private List<CustomRoomConfig> rooms = new ArrayList<>();
    private CustomEndingConfig ending;

    public String getChapterId() {
        return chapterId;
    }

    public void setChapterId(String chapterId) {
        this.chapterId = chapterId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getStartRoomId() {
        return startRoomId;
    }

    public void setStartRoomId(String startRoomId) {
        this.startRoomId = startRoomId;
    }

    public List<CustomRoomConfig> getRooms() {
        return rooms;
    }

    public void setRooms(List<CustomRoomConfig> rooms) {
        this.rooms = rooms;
    }

    public CustomEndingConfig getEnding() {
        return ending;
    }

    public void setEnding(CustomEndingConfig ending) {
        this.ending = ending;
    }
}
