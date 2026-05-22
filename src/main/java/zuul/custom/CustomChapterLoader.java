package zuul.custom;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Path;

public class CustomChapterLoader {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public CustomChapterConfig load(Path path) throws IOException {
        return objectMapper.readValue(path.toFile(), CustomChapterConfig.class);
    }
}
