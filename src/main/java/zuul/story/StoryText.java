package zuul.story;

public class StoryText {

    private final StoryBeat beat;
    private final String text;

    public StoryText(StoryBeat beat, String text) {
        this.beat = beat;
        this.text = text;
    }

    public StoryBeat getBeat() {
        return beat;
    }

    public String getText() {
        return text;
    }
}
