package zuul.web;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WebJsonTest {

    private final WebJson json = new WebJson();

    @Test
    void readsAndWritesActionRequests() {
        GameActionRequest request = json.read("""
                {"type":"MOVE","payload":{"direction":"north"}}
                """, GameActionRequest.class);

        assertEquals(GameAction.MOVE, request.getType());
        assertEquals("north", request.value("direction"));
        assertTrue(json.write(Map.of("ok", true)).contains("\"ok\":true"));
    }

    @Test
    void rejectsMalformedJson() {
        assertThrows(IllegalArgumentException.class, () -> json.read("{", GameActionRequest.class));
    }
}
