package zuul.story;

import zuul.state.WorldState;

public class StoryFlagCondition {

    private final String flag;
    private final boolean expectedValue;

    public StoryFlagCondition(String flag, boolean expectedValue) {
        this.flag = flag;
        this.expectedValue = expectedValue;
    }

    public boolean matches(WorldState worldState) {
        return worldState.getBoolean(flag) == expectedValue;
    }
}
