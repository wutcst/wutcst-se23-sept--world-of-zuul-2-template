package zuul.ending;

import zuul.player.Player;
import zuul.state.WorldState;

public class EndingResolver {

    public String resolve(Player player, WorldState worldState) {
        if (worldState.getBoolean("creator_mode_unlocked")) {
            return "Ending: Write Your Own Chapter.";
        }
        if (worldState.getBoolean("cycle_inherited")) {
            return "Ending: Throned Fate.";
        }
        if (!player.isAlive()) {
            return "Ending: Broken Fate. The dice roll again, and another version of you wakes in the hall.";
        }
        if (worldState.getBoolean("final_boss_defeated")) {
            return "The Zuul Overlord falls. The Fate Core waits for your final choice.";
        }
        return "Ending: The adventure is not complete.";
    }
}
