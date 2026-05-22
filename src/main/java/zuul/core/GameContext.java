package zuul.core;

import zuul.player.Player;
import zuul.custom.CustomBattleState;
import zuul.custom.CustomPuzzleState;
import zuul.ending.FinalChoice;
import zuul.state.WorldState;
import zuul.state.GamePhase;
import zuul.world.Room;
import zuul.world.WorldMap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameContext {

    private Player player;
    private WorldMap worldMap;
    private Room currentRoom;
    private WorldState worldState;
    private String activeMiniGameSessionId;
    private String activeEventId;
    private CustomBattleState activeCustomBattle;
    private CustomPuzzleState activeCustomPuzzle;
    private List<FinalChoice> activeFinalChoices = new ArrayList<>();
    private GamePhase phase = GamePhase.EXPLORE;

    public GameContext(Player player, WorldMap worldMap, Room currentRoom, WorldState worldState) {
        this.player = player;
        this.worldMap = worldMap;
        this.currentRoom = currentRoom;
        this.worldState = worldState;
    }

    public boolean hasActiveMiniGame() {
        return activeMiniGameSessionId != null;
    }

    public void startMiniGame(String sessionId, String eventId) {
        this.activeMiniGameSessionId = sessionId;
        this.activeEventId = eventId;
        this.phase = GamePhase.MINIGAME;
    }

    public void clearActiveMiniGame() {
        this.activeMiniGameSessionId = null;
        this.activeEventId = null;
        this.phase = GamePhase.EXPLORE;
    }

    public Player getPlayer() {
        return player;
    }

    public void reset(Player player, WorldMap worldMap, Room currentRoom, WorldState worldState) {
        this.player = player;
        this.worldMap = worldMap;
        this.currentRoom = currentRoom;
        this.worldState = worldState;
        this.activeMiniGameSessionId = null;
        this.activeEventId = null;
        this.activeCustomBattle = null;
        this.activeCustomPuzzle = null;
        this.activeFinalChoices.clear();
        this.phase = GamePhase.EXPLORE;
    }

    public WorldMap getWorldMap() {
        return worldMap;
    }

    public void setWorldMap(WorldMap worldMap) {
        this.worldMap = worldMap;
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public void setCurrentRoom(Room currentRoom) {
        this.currentRoom = currentRoom;
    }

    public WorldState getWorldState() {
        return worldState;
    }

    public String getActiveMiniGameSessionId() {
        return activeMiniGameSessionId;
    }

    public String getActiveEventId() {
        return activeEventId;
    }

    public boolean hasActiveFinalChoices() {
        return !activeFinalChoices.isEmpty();
    }

    public void setActiveFinalChoices(List<FinalChoice> activeFinalChoices) {
        this.activeFinalChoices = new ArrayList<>(activeFinalChoices);
        this.phase = GamePhase.FINAL_CHOICE;
    }

    public List<FinalChoice> getActiveFinalChoices() {
        return Collections.unmodifiableList(activeFinalChoices);
    }

    public void clearActiveFinalChoices() {
        activeFinalChoices.clear();
        this.phase = GamePhase.EXPLORE;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    public boolean hasActiveCustomBattle() {
        return activeCustomBattle != null;
    }

    public CustomBattleState getActiveCustomBattle() {
        return activeCustomBattle;
    }

    public void startCustomBattle(CustomBattleState activeCustomBattle) {
        this.activeCustomBattle = activeCustomBattle;
        this.phase = GamePhase.CUSTOM_BATTLE;
    }

    public void clearActiveCustomBattle() {
        this.activeCustomBattle = null;
        this.phase = GamePhase.EXPLORE;
    }

    public boolean hasActiveCustomPuzzle() {
        return activeCustomPuzzle != null;
    }

    public CustomPuzzleState getActiveCustomPuzzle() {
        return activeCustomPuzzle;
    }

    public void startCustomPuzzle(CustomPuzzleState activeCustomPuzzle) {
        this.activeCustomPuzzle = activeCustomPuzzle;
        this.phase = GamePhase.CUSTOM_PUZZLE;
    }

    public void clearActiveCustomPuzzle() {
        this.activeCustomPuzzle = null;
        this.phase = GamePhase.EXPLORE;
    }
}
