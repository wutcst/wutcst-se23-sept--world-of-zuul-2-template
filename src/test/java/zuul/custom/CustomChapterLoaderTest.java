package zuul.custom;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomChapterLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void loadsCustomChapterJson() throws IOException {
        Path file = tempDir.resolve("chapter.json");
        Files.writeString(file, """
                {
                  "chapterId": "sample",
                  "title": "Sample",
                  "author": "Tester",
                  "startRoomId": "start",
                  "rooms": [
                    {
                      "roomId": "start",
                      "name": "Start",
                      "description": "A start room.",
                      "event": {
                        "type": "story",
                        "text": "Hello"
                      }
                    }
                  ]
                }
                """);

        CustomChapterConfig config = new CustomChapterLoader().load(file);

        assertEquals("sample", config.getChapterId());
        assertEquals(1, config.getRooms().size());
    }
}
