package zuul.web;

import java.nio.file.Path;

public final class WebMain {

    private WebMain() {
    }

    public static void main(String[] args) {
        int port = Integer.parseInt(System.getenv().getOrDefault("ZUUL_PORT", "7070"));
        GameSessionService service = new GameSessionService(Path.of("."), Path.of("custom-chapters"));
        new WebApi(service).createApp().start(port);
        System.out.println("World of Zuul web UI: http://127.0.0.1:" + port);
    }
}
