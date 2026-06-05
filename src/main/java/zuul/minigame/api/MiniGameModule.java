package zuul.minigame.api;

public interface MiniGameModule {

    MiniGameDescriptor getDescriptor();

    void initialize(MiniGameContext context);

    MiniGameSession createSession(MiniGameStartRequest request);
}
