package zuul.core;

public class Command {

    private final String verb;
    private final String argument;

    public Command(String verb, String argument) {
        this.verb = verb;
        this.argument = argument;
    }

    public String getVerb() {
        return verb;
    }

    public String getArgument() {
        return argument;
    }
}
