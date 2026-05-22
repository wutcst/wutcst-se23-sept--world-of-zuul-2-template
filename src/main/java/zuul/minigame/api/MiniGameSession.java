package zuul.minigame.api;

public interface MiniGameSession {

    String getSessionId();

    MiniGameResponse start();

    MiniGameResponse handleMessage(MiniGameMessage message);

    boolean isFinished();

    MiniGameResult getResult();
}
