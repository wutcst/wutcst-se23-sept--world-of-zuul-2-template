package zuul.world;

import zuul.story.StoryTextProvider;

public class RoomFactory {

    private final StoryTextProvider storyTextProvider;

    public RoomFactory() {
        this(new StoryTextProvider());
    }

    public RoomFactory(StoryTextProvider storyTextProvider) {
        this.storyTextProvider = storyTextProvider;
    }

    public WorldMap createWorld() {
        Room hall = room("fate_hall", "Fate Hall", "A broken map lies under a hanging fate die. Paths branch toward memory, order, and soul.");
        Room library = room("memory_library", "Memory Library", "Forbidden books whisper: the first number hides in fate.");
        Room shelf = room("broken_shelf", "Broken Shelf", "A damaged shelf hides loose pages and a truth Zuul tried to bury.");
        Room mirror = room("mirror_corridor", "Mirror Corridor", "Mirrors line the hall. The door reads: do not seek the largest number, arrive exactly.");
        Room brokenMirror = room("broken_mirror_room", "Broken Mirror Room", "A failed reflection waits here, proving that failure can open another door.");
        Room runeFloor = room("rune_floor", "Rune Floor", "Four runes glow: north=1, east=2, west=5, south=6.");
        Room altar = room("order_altar", "Order Altar", "Two stone dice rest beneath a cracked skylight. The altar waits for order.");
        Room storage = room("material_storage", "Material Storage", "Dusty crates hold a broken bell and silver thread.");
        Room garden = room("soul_garden", "Soul Garden", "Runes bloom among black vines and silver moss.");
        Room pool = room("whisper_pool", "Whisper Pool", "The water whispers that a bell needs form, soul, and binding.");
        Room workshop = room("alchemy_workshop", "Alchemy Workshop", "Tools, scraps, and a half-finished soul bell wait here.");
        Room sealGate = room("triple_seal_gate", "Triple Seal Gate", "Three locks ask for memory, order, and soul, but broken fate may also pass.");
        Room throne = room("zuul_throne", "Zuul Throne", "The Zuul Overlord stands before the corrupted fate core.");

        hall.setExit(Direction.NORTH, library);
        hall.setExit(Direction.EAST, mirror);
        hall.setExit(Direction.SOUTH, runeFloor);
        hall.setExit(Direction.WEST, workshop);
        library.setExit(Direction.SOUTH, hall);
        library.setExit(Direction.WEST, shelf);
        shelf.setExit(Direction.EAST, library);
        mirror.setExit(Direction.WEST, hall);
        mirror.setExit(Direction.NORTH, brokenMirror);
        brokenMirror.setExit(Direction.SOUTH, mirror);
        runeFloor.setExit(Direction.NORTH, hall);
        runeFloor.setExit(Direction.SOUTH, altar);
        altar.setExit(Direction.NORTH, runeFloor);
        altar.setExit(Direction.SOUTH, garden);
        garden.setExit(Direction.NORTH, altar);
        garden.setExit(Direction.WEST, storage);
        garden.setExit(Direction.EAST, pool);
        storage.setExit(Direction.EAST, garden);
        pool.setExit(Direction.WEST, garden);
        workshop.setExit(Direction.EAST, hall);
        workshop.setExit(Direction.SOUTH, sealGate);
        sealGate.setExit(Direction.NORTH, workshop);
        sealGate.setExit(Direction.SOUTH, throne);
        throne.setExit(Direction.NORTH, sealGate);

        library.setEventId("library_clue_event");
        shelf.setEventId("broken_shelf_event");
        mirror.setPuzzleId("mirror_number_door");
        mirror.setSolvedDescription("The mirror is quiet now. Your reflection nods instead of mimicking you.");
        brokenMirror.setEventId("broken_mirror_event");
        runeFloor.setPuzzleId("rune_direction_sequence");
        runeFloor.setSolvedDescription("The rune floor now glows in a stable south-north-east-west pattern.");
        altar.setEventId("altar_dice_event");
        storage.setEventId("material_storage_event");
        garden.setEventId("garden_link_event");
        pool.setEventId("whisper_pool_event");
        workshop.setPuzzleId("soul_bell_formula");
        sealGate.setPuzzleId("triple_seal_gate");
        sealGate.setSolvedDescription("The three seals hang open. Warm throne-light spills through the final passage.");
        throne.setEventId("boss_door_event");

        WorldMap worldMap = new WorldMap(hall);
        worldMap.addRoom(library);
        worldMap.addRoom(shelf);
        worldMap.addRoom(mirror);
        worldMap.addRoom(brokenMirror);
        worldMap.addRoom(runeFloor);
        worldMap.addRoom(altar);
        worldMap.addRoom(storage);
        worldMap.addRoom(garden);
        worldMap.addRoom(pool);
        worldMap.addRoom(workshop);
        worldMap.addRoom(sealGate);
        worldMap.addRoom(throne);
        return worldMap;
    }

    private Room room(String id, String fallbackName, String fallbackDescription) {
        return new Room(
                id,
                storyTextProvider.get("room." + id + ".name", fallbackName),
                storyTextProvider.get("room." + id + ".description", fallbackDescription)
        );
    }
}
