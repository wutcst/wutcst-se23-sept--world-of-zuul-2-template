package zuul.custom;

import zuul.world.WorldMap;

public class CustomChapter {

    private final CustomChapterConfig config;
    private final WorldMap worldMap;

    public CustomChapter(CustomChapterConfig config, WorldMap worldMap) {
        this.config = config;
        this.worldMap = worldMap;
    }

    public CustomChapterConfig getConfig() {
        return config;
    }

    public WorldMap getWorldMap() {
        return worldMap;
    }
}
