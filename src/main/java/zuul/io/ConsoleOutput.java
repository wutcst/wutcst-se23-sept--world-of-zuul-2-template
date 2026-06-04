package zuul.io;

public class ConsoleOutput implements GameOutput {

    @Override
    public void println(String text) {
        System.out.println(text);
    }
}
