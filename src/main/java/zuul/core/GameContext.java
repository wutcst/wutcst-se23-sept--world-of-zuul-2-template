package zuul.core;

import zuul.player.Player;
import zuul.custom.CustomBattleState;
import zuul.custom.CustomPuzzleState;
import zuul.ending.FinalChoice;
import zuul.minigame.api.MiniGameResult;
import zuul.state.WorldState;
import zuul.state.GamePhase;
import zuul.world.Room;
import zuul.world.WorldMap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GameContext {

    private Player player;
    private WorldMap worldMap;
    private Room currentRoom;
    private WorldState worldState;
    private String activeMiniGameSessionId;
    private String activeEventId;
    private String activeMiniGameId;
    private String activeMiniGameDifficulty;
    private PendingMiniGameOutcome pendingMiniGameOutcome;
    private CustomBattleState activeCustomBattle;
    private CustomPuzzleState activeCustomPuzzle;
    private List<FinalChoice> activeFinalChoices = new ArrayList<>();
    private String activeRoomEventId;
    private String activeRoomEventRoomId;
    private String activeRoomEventReturnRoomId;
    private EventCheckpoint activeRoomEventCheckpoint;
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

    public void startMiniGame(String sessionId, String eventId, String miniGameId, String difficulty) {
        this.activeMiniGameSessionId = sessionId;
        this.activeEventId = eventId;
        this.activeMiniGameId = miniGameId;
        this.activeMiniGameDifficulty = difficulty;
        this.phase = GamePhase.MINIGAME;
    }

    public void clearActiveMiniGame() {
        this.activeMiniGameSessionId = null;
        this.activeEventId = null;
        this.activeMiniGameId = null;
        this.activeMiniGameDifficulty = null;
        this.phase = GamePhase.EXPLORE;
    }

    public boolean hasPendingMiniGameOutcome() {
        return pendingMiniGameOutcome != null;
    }

    public PendingMiniGameOutcome getPendingMiniGameOutcome() {
        return pendingMiniGameOutcome;
    }

    public void setPendingMiniGameOutcome(String miniGameId, String eventId, String difficulty,
                                          MiniGameResult result, String resolutionText) {
        this.pendingMiniGameOutcome = new PendingMiniGameOutcome(miniGameId, eventId, difficulty, result, resolutionText);
    }

    public void clearPendingMiniGameOutcome() {
        this.pendingMiniGameOutcome = null;
    }

    public void startRoomEvent(String roomId, String eventId, String returnRoomId) {
        startRoomEvent(roomId, eventId, returnRoomId, captureEventCheckpoint());
    }

    public void startRoomEvent(String roomId, String eventId, String returnRoomId, EventCheckpoint checkpoint) {
        if (eventId == null || eventId.isBlank()) {
            return;
        }
        this.activeRoomEventRoomId = roomId;
        this.activeRoomEventId = eventId;
        this.activeRoomEventReturnRoomId = returnRoomId;
        this.activeRoomEventCheckpoint = checkpoint;
    }

    public boolean hasUnresolvedRoomEvent() {
        return activeRoomEventId != null
                && !worldState.getBoolean("event_completed." + activeRoomEventId);
    }

    public String getActiveRoomEventId() {
        return activeRoomEventId;
    }

    public String getActiveRoomEventRoomId() {
        return activeRoomEventRoomId;
    }

    public void completeRoomEvent(String eventId) {
        if (activeRoomEventId != null && activeRoomEventId.equals(eventId)) {
            clearActiveRoomEvent();
        }
    }

    public void clearActiveRoomEvent() {
        activeRoomEventId = null;
        activeRoomEventRoomId = null;
        activeRoomEventReturnRoomId = null;
        activeRoomEventCheckpoint = null;
    }

    public void rollbackActiveRoomEvent() {
        clearActiveMiniGame();
        clearPendingMiniGameOutcome();
        clearActiveCustomBattle();
        clearActiveCustomPuzzle();
        clearActiveFinalChoices();
        if (activeRoomEventCheckpoint != null) {
            restoreEventCheckpoint(activeRoomEventCheckpoint);
        }
        if (activeRoomEventReturnRoomId != null) {
            Room returnRoom = worldMap.getRoom(activeRoomEventReturnRoomId);
            if (returnRoom != null) {
                currentRoom = returnRoom;
            }
        }
        clearActiveRoomEvent();
        phase = GamePhase.EXPLORE;
    }

    public EventCheckpoint captureEventCheckpoint() {
        return new EventCheckpoint(
                currentRoom == null ? null : currentRoom.getId(),
                player.getHealth(),
                List.copyOf(player.getInventory().getItems()),
                Set.copyOf(player.getStatuses()),
                new HashMap<>(worldState.getFlags()),
                new HashMap<>(worldState.getCounters())
        );
    }

    private void restoreEventCheckpoint(EventCheckpoint checkpoint) {
        player.setHealth(checkpoint.playerHealth());
        player.getInventory().replaceItems(checkpoint.inventoryItems());
        player.replaceStatuses(checkpoint.statuses());
        worldState.replaceFlags(checkpoint.flags());
        worldState.replaceCounters(checkpoint.counters());
        if (checkpoint.roomId() != null) {
            Room checkpointRoom = worldMap.getRoom(checkpoint.roomId());
            if (checkpointRoom != null) {
                currentRoom = checkpointRoom;
            }
        }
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
        this.activeMiniGameId = null;
        this.activeMiniGameDifficulty = null;
        this.pendingMiniGameOutcome = null;
        this.activeCustomBattle = null;
        this.activeCustomPuzzle = null;
        this.activeFinalChoices.clear();
        clearActiveRoomEvent();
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

    public String getActiveMiniGameId() {
        return activeMiniGameId;
    }

    public String getActiveMiniGameDifficulty() {
        return activeMiniGameDifficulty;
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

    public record PendingMiniGameOutcome(
            String miniGameId,
            String eventId,
            String difficulty,
            MiniGameResult result,
            String resolutionText
    ) {}

    public record EventCheckpoint(
            String roomId,
            int playerHealth,
            List<String> inventoryItems,
            Set<String> statuses,
            Map<String, Boolean> flags,
            Map<String, Integer> counters
    ) {}
}
