package zuul.ending;

public class FinalChoice {

    private final int number;
    private final FinalChoiceType type;

    public FinalChoice(int number, FinalChoiceType type) {
        this.number = number;
        this.type = type;
    }

    public int getNumber() {
        return number;
    }

    public FinalChoiceType getType() {
        return type;
    }

    public String describe() {
        return number + ". " + type.getLabel() + " [" + type.getId() + "]";
    }
}
