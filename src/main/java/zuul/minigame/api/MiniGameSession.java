package zuul.minigame.api;

public interface MiniGameSession {

    String getSessionId();

    String getMiniGameId();

    String getEventId();

    String getDifficulty();

    MiniGameResponse start();

    MiniGameResponse handleMessage(MiniGameMessage message);

    default MiniGameResponse refresh() {
        return null;
    }

    MiniGameViewState viewState();

    boolean isFinished();

    MiniGameResult getResult();
}
