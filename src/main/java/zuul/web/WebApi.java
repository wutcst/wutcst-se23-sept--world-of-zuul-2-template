package zuul.web;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.staticfiles.Location;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class WebApi {

    private final GameSessionService service;
    private final WebJson json;

    public WebApi(GameSessionService service) {
        this(service, new WebJson());
    }

    WebApi(GameSessionService service, WebJson json) {
        this.service = service;
        this.json = json;
    }

    public Javalin createApp() {
        return Javalin.create(config -> {
            configureStaticFiles(config);
            config.routes.exception(InvalidGameActionException.class, (error, ctx) ->
                    write(ctx.status(409), new ErrorResponse(error.getCode(), error.getMessageKey())));
            config.routes.exception(IllegalArgumentException.class, (error, ctx) ->
                    write(ctx.status(400), new ErrorResponse("INVALID_REQUEST", error.getMessage())));
            config.routes.get("/api/game/state", ctx -> write(ctx, service.snapshot(locale(ctx))));
            config.routes.post("/api/game/new", ctx -> write(ctx, service.newGame(locale(ctx))));
            config.routes.post("/api/game/continue", ctx -> write(ctx, service.continueGame(locale(ctx))));
            config.routes.post("/api/game/actions", ctx -> write(ctx,
                    service.perform(json.read(ctx.body(), GameActionRequest.class), locale(ctx))));
            config.routes.get("/api/game/saves", ctx -> write(ctx, service.listSaves()));
            config.routes.post("/api/game/saves", ctx -> {
                SaveRequest request = json.read(ctx.body(), SaveRequest.class);
                write(ctx, service.save(request.id(), locale(ctx)));
            });
            config.routes.post("/api/game/saves/{id}/load", ctx -> write(ctx, service.load(ctx.pathParam("id"), locale(ctx))));
            config.routes.delete("/api/game/saves/{id}", ctx -> write(ctx, service.deleteSave(ctx.pathParam("id"), locale(ctx))));
        });
    }

    private void configureStaticFiles(io.javalin.config.JavalinConfig config) {
        if (Files.isDirectory(Path.of("web", "dist"))) {
            config.staticFiles.add(staticFiles -> {
                staticFiles.directory = "web/dist";
                staticFiles.location = Location.EXTERNAL;
                staticFiles.hostedPath = "/";
            });
            config.spaRoot.addFile("/", "web/dist/index.html", Location.EXTERNAL);
            return;
        }
        config.staticFiles.add(staticFiles -> {
            staticFiles.directory = "/public";
            staticFiles.location = Location.CLASSPATH;
            staticFiles.hostedPath = "/";
        });
        config.spaRoot.addFile("/", "/public/index.html", Location.CLASSPATH);
    }

    private String locale(Context ctx) {
        return ctx.queryParamAsClass("locale", String.class).getOrDefault("zh-CN");
    }

    private void write(Context ctx, Object value) {
        ctx.contentType("application/json; charset=utf-8");
        ctx.result(json.write(value));
    }

    public record SaveRequest(String id) {}

    public record ErrorResponse(String code, String messageKey) {}
}
