package zuul.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommandParserTest {

    @Test
    void parsesBagAsInventoryAlias() {
        Command command = new CommandParser().parse("bag");

        assertEquals("inventory", command.getVerb());
        assertEquals("", command.getArgument());
    }

    @Test
    void parsesDirectionShortcutAsGoCommand() {
        Command command = new CommandParser().parse("n");

        assertEquals("go", command.getVerb());
        assertEquals("north", command.getArgument());
    }
}
