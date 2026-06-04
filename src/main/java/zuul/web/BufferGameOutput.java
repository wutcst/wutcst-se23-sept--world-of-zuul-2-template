package zuul.web;

import zuul.io.GameOutput;

import java.util.ArrayList;
import java.util.List;

public class BufferGameOutput implements GameOutput {

    private final List<String> lines = new ArrayList<>();

    @Override
    public void println(String text) {
        if (text == null || text.isBlank()) {
            return;
        }
        for (String line : text.split("\\R")) {
            if (!line.isBlank()) {
                lines.add(line);
            }
        }
    }

    public List<String> drain() {
        List<String> drained = List.copyOf(lines);
        lines.clear();
        return drained;
    }

    public void clear() {
        lines.clear();
    }
}
