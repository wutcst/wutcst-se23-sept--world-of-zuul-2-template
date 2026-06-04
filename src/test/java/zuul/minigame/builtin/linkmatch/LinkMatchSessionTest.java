package zuul.minigame.builtin.linkmatch;

import org.junit.jupiter.api.Test;
import zuul.minigame.api.MiniGameResponse;
import zuul.minigame.api.MiniGameResultType;
import zuul.minigame.api.MiniGameStartRequest;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LinkMatchSessionTest {

    @Test
    void refreshAppliesTimeoutFailure() {
        LinkMatchSession session = new LinkMatchSession(
                new MiniGameStartRequest("link_match", "garden_link_event", "normal",
                        Map.of("size", 6, "durationSeconds", 0)),
                new Random(7),
                Clock.fixed(Instant.parse("2026-06-03T00:00:00Z"), ZoneId.of("UTC"))
        );

        MiniGameResponse response = session.refresh();

        assertNotNull(response);
        assertTrue(response.isFinished());
        assertEquals(MiniGameResultType.FAILURE, response.getResult().getType());
        assertEquals("timeout", session.viewState().phase());
    }
}
