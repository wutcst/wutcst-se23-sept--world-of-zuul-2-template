package zuul.custom;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomChapterValidatorTest {

    @Test
    void findsMissingExitTargetAndInvalidMiniGame() {
        CustomChapterConfig config = new CustomChapterConfig();
        config.setChapterId("bad");
        config.setStartRoomId("start");

        CustomRoomConfig room = new CustomRoomConfig();
        room.setRoomId("start");
        room.setName("Start");
        room.setDescription("Start");
        room.setExits(Map.of("north", "missing"));
        CustomEventConfig event = new CustomEventConfig();
        event.setType("minigame");
        event.setMiniGameId("unknown");
        room.setEvent(event);
        config.setRooms(List.of(room));

        List<String> errors = new CustomChapterValidator(Set.of("dice_check")).validate(config);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(error -> error.contains("missing")));
        assertTrue(errors.stream().anyMatch(error -> error.contains("not registered")));
    }
}
