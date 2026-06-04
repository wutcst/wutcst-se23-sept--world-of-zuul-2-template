package zuul.ending;

import zuul.custom.LegacyBossArchive;
import zuul.core.GameContext;

import java.nio.file.Path;

public class FinalChoiceResolver {

    private final LegacyBossArchive legacyBossArchive;

    public FinalChoiceResolver() {
        this(new LegacyBossArchive(Path.of("legacy-boss.json")));
    }

    public FinalChoiceResolver(LegacyBossArchive legacyBossArchive) {
        this.legacyBossArchive = legacyBossArchive;
    }

    public FinalChoiceResult resolve(FinalChoiceType choiceType, GameContext context) {
        return switch (choiceType) {
            case SIT_ON_THRONE -> sitOnThrone(context);
            case QUESTION_CORE -> questionCore(context);
            case REFUSE_THRONE -> refuseThrone(context);
            case BREAK_CORE -> breakCore(context);
            case CALL_UNCERTAIN_SELF -> callUncertainSelf(context);
            case WRITE_OWN_CHAPTER -> writeOwnChapter(context);
        };
    }

    private FinalChoiceResult sitOnThrone(GameContext context) {
        context.getWorldState().setBoolean("cycle_inherited", true);
        context.getWorldState().setBoolean("legacy_boss_saved", true);
        legacyBossArchive.saveFromPlayer(context.getPlayer(), context.getWorldState());
        return new FinalChoiceResult("""
                Ending: Throned Fate.
                You sit on the throne.

                At first, it feels like victory.
                Then footsteps echo from Fate Hall.

                Another challenger has awakened.
                You try to stand, but black mist binds your arms to the throne.

                You did not defeat the Zuul Overlord.
                You became the next one.

                Legacy boss saved to legacy-boss.json.
                """, true);
    }

    private FinalChoiceResult questionCore(GameContext context) {
        context.getWorldState().setBoolean("uncertain_self_defeated", true);
        return new FinalChoiceResult("""
                Ending: Defiant Fate.
                You question the Fate Core, and the hidden self inside it answers.

                The battle is brutal, but your first act of doubt breaks the easiest chain.
                The loop survives, wounded but not ended.
                """, true);
    }

    private FinalChoiceResult refuseThrone(GameContext context) {
        context.getWorldState().setBoolean("uncertain_self_defeated", true);
        return new FinalChoiceResult("""
                Ending: Nameless Fate.
                You refuse the throne and refuse the title attached to it.

                The Fate Core cannot name you, and for one quiet moment the loop loses its next ruler.
                """, true);
    }

    private FinalChoiceResult breakCore(GameContext context) {
        context.getWorldState().setBoolean("uncertain_self_defeated", true);
        context.getWorldState().setBoolean("anti_cycle_authority", true);
        return new FinalChoiceResult("""
                Ending: Fractured Fate.
                You strike the Fate Core shell.

                It does not shatter completely, but the old rules can no longer heal themselves.
                You have learned how to wound destiny.
                """, true);
    }

    private FinalChoiceResult callUncertainSelf(GameContext context) {
        context.getWorldState().setBoolean("uncertain_self_defeated", true);
        context.getWorldState().setBoolean("anti_cycle_authority", true);
        return new FinalChoiceResult("""
                Ending: True Fate.
                You call another self from the center of the loop.

                It wears your failures like armor.
                You defeat it not by becoming stronger, but by refusing to repeat it.
                """, true);
    }

    private FinalChoiceResult writeOwnChapter(GameContext context) {
        context.getWorldState().setBoolean("uncertain_self_defeated", true);
        context.getWorldState().setBoolean("anti_cycle_authority", true);
        context.getWorldState().setBoolean("cycle_broken", true);
        context.getWorldState().setBoolean("creator_mode_unlocked", true);
        return new FinalChoiceResult("""
                Ending: Write Your Own Chapter.
                You do not sit on the throne.
                You do not destroy the world.

                You reach into the blank page inside the Fate Core.

                The dice stop turning.
                The mirrors stop imitating.
                Nameless books close across the library.

                Zuul never needed a new king.
                It needed someone willing to end the loop.

                You have ended uncertain fate.
                Now, begin writing your own chapter.

                Creator Mode unlocked.
                Type `custom list` to see available custom chapters.
                """, false);
    }
}
