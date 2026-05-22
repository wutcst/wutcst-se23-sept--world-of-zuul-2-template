package zuul.ending;

public enum FinalChoiceType {
    SIT_ON_THRONE("sit_on_throne", "Sit on the throne"),
    QUESTION_CORE("question_core", "Question the Fate Core"),
    REFUSE_THRONE("refuse_throne", "Refuse the throne"),
    BREAK_CORE("break_core", "Break the Fate Core shell"),
    CALL_UNCERTAIN_SELF("call_uncertain_self", "Call the uncertain self"),
    WRITE_OWN_CHAPTER("write_own_chapter", "Write your own chapter");

    private final String id;
    private final String label;

    FinalChoiceType(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public static FinalChoiceType fromId(String id) {
        for (FinalChoiceType type : values()) {
            if (type.id.equalsIgnoreCase(id) || type.name().equalsIgnoreCase(id)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown final choice: " + id);
    }
}
