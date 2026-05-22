package zuul.story;

import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

public class StoryTextProvider {

    private final Map<StoryBeat, StoryText> texts = new EnumMap<>(StoryBeat.class);
    private final Properties resources = new Properties();

    public StoryTextProvider() {
        try (var input = StoryTextProvider.class.getResourceAsStream("/story/en/story-text.properties")) {
            if (input != null) {
                resources.load(input);
            }
        } catch (Exception ignored) {
            // Built-in story beats below keep the game playable without external resources.
        }
        register(StoryBeat.INTRO, """
                You wake in Fate Hall.
                Above you, a die turns without ever falling.

                You do not remember why you came here.
                But old scratches on the wall look like your own handwriting:

                Do not trust the first victory.
                Do not sit on the throne.
                Find the blank.
                """);
        register(StoryBeat.FINAL_CHOICE, """
                The Fate Core unfolds like a silent book.
                It does not offer freedom.
                It offers only the choices you earned.
                """);
        register(StoryBeat.CREATOR_MODE, """
                The Fate Core has not vanished.
                It has become a blank page.

                You are no longer the challenger.
                You are no longer the Zuul Overlord.

                You are the writer.
                """);
    }

    public String get(StoryBeat beat) {
        String resourceKey = "beat." + beat.name().toLowerCase();
        if (resources.containsKey(resourceKey)) {
            return resources.getProperty(resourceKey);
        }
        StoryText storyText = texts.get(beat);
        return storyText == null ? "" : storyText.getText();
    }

    public String get(String key, String fallback) {
        return resources.getProperty(key, fallback);
    }

    public boolean exists(String key) {
        return resources.containsKey(key);
    }

    private void register(StoryBeat beat, String text) {
        texts.put(beat, new StoryText(beat, text));
    }
}
