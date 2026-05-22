package zuul.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class WorldMapTest {

    @Test
    void mainMapConnectsFateHallToKeyRegions() {
        WorldMap worldMap = new RoomFactory().createWorld();
        Room hall = worldMap.getStartRoom();

        assertEquals("fate_hall", hall.getId());
        assertNotNull(hall.getExit(Direction.NORTH));
        assertNotNull(hall.getExit(Direction.EAST));
        assertNotNull(hall.getExit(Direction.SOUTH));
        assertNotNull(hall.getExit(Direction.WEST));
    }
}
