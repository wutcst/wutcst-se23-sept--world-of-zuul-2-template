package zuul.io;

import java.util.Scanner;

public class ConsoleInput implements GameInput {

    private final Scanner scanner = new Scanner(System.in);

    @Override
    public String readLine() {
        if (!scanner.hasNextLine()) {
            return "quit";
        }
        return scanner.nextLine();
    }
}
