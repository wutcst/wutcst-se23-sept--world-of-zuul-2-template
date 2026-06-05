package zuul.ending;

public class FinalChoiceResult {

    private final String text;
    private final boolean gameCompleted;

    public FinalChoiceResult(String text, boolean gameCompleted) {
        this.text = text;
        this.gameCompleted = gameCompleted;
    }

    public String getText() {
        return text;
    }

    public boolean isGameCompleted() {
        return gameCompleted;
    }
}
