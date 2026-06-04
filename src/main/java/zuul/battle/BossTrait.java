package zuul.battle;

public class BossTrait {

    private final String id;
    private final String description;

    public BossTrait(String id, String description) {
        this.id = id;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }
}
