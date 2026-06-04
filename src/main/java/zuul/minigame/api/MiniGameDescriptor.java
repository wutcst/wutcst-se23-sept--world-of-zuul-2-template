package zuul.minigame.api;

public class MiniGameDescriptor {

    private final String id;
    private final String name;
    private final String description;
    private final String version;

    public MiniGameDescriptor(String id, String name, String description, String version) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.version = version;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getVersion() {
        return version;
    }
}
