package zuul.web;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BufferGameOutputTest {

    @Test
    void splitsMultilineMessagesAndDrainsBuffer() {
        BufferGameOutput output = new BufferGameOutput();
        output.println("first\n\nsecond");
        output.println(null);

        assertEquals(List.of("first", "second"), output.drain());
        assertTrue(output.drain().isEmpty());

        output.println("third");
        output.clear();
        assertTrue(output.drain().isEmpty());
    }
}
