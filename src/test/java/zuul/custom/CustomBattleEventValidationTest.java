package zuul.custom;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomBattleEventValidationTest {

    @Test
    void acceptsLegacyBossSourceWithoutStats() {
        CustomChapterConfig config = new CustomChapterConfig();
        config.setChapterId("legacy");
        config.setStartRoomId("arena");

        CustomRoomConfig room = new CustomRoomConfig();
        room.setRoomId("arena");
        room.setName("Arena");
        room.setDescription("Test arena");
        CustomEventConfig event = new CustomEventConfig();
        event.setType("battle");
        CustomEnemyConfig enemy = new CustomEnemyConfig();
        enemy.setSource("legacy_boss");
        event.setEnemy(enemy);
        room.setEvent(event);
        config.setRooms(List.of(room));

        List<String> errors = new CustomChapterValidator(Set.of()).validate(config);

        assertTrue(errors.isEmpty());
    }
}
