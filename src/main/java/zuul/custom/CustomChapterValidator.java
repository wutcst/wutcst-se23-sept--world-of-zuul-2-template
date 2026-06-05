package zuul.custom;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CustomChapterValidator {

    private static final Set<String> VALID_EVENT_TYPES = Set.of("story", "reward", "minigame", "battle", "puzzle", "setFlag", "ending");
    private final Set<String> registeredMiniGameIds;
    private final Set<String> registeredItemIds;

    public CustomChapterValidator(Set<String> registeredMiniGameIds) {
        this(registeredMiniGameIds, Set.of());
    }

    public CustomChapterValidator(Set<String> registeredMiniGameIds, Set<String> registeredItemIds) {
        this.registeredMiniGameIds = Set.copyOf(registeredMiniGameIds);
        this.registeredItemIds = Set.copyOf(registeredItemIds);
    }

    public List<String> validate(CustomChapterConfig config) {
        List<String> errors = new ArrayList<>();
        if (isBlank(config.getChapterId())) {
            errors.add("chapterId must not be empty.");
        }
        if (isBlank(config.getStartRoomId())) {
            errors.add("startRoomId must not be empty.");
        }
        if (config.getRooms() == null || config.getRooms().isEmpty()) {
            errors.add("At least one room is required.");
            return errors;
        }

        Set<String> roomIds = new HashSet<>();
        for (CustomRoomConfig room : config.getRooms()) {
            if (isBlank(room.getRoomId())) {
                errors.add("roomId must not be empty.");
                continue;
            }
            if (!roomIds.add(room.getRoomId())) {
                errors.add("Duplicate roomId: " + room.getRoomId());
            }
        }

        if (!roomIds.contains(config.getStartRoomId())) {
            errors.add("startRoomId does not exist: " + config.getStartRoomId());
        }

        boolean hasEndingOrMiniGame = false;
        for (CustomRoomConfig room : config.getRooms()) {
            if (room.getExits() != null) {
                room.getExits().forEach((direction, targetRoomId) -> {
                    if (!roomIds.contains(targetRoomId)) {
                        errors.add("Exit target " + targetRoomId + " does not exist.");
                    }
                });
            }

            CustomEventConfig event = room.getEvent();
            if (event != null) {
                validateEvent(event, errors);
                if ("ending".equals(event.getType()) || "minigame".equals(event.getType())
                        || "battle".equals(event.getType()) || "puzzle".equals(event.getType())) {
                    hasEndingOrMiniGame = true;
                }
            }
        }

        if (!hasEndingOrMiniGame && config.getEnding() == null) {
            errors.add("At least one ending or mini-game event is recommended for a playable chapter.");
        }
        return errors;
    }

    private void validateEvent(CustomEventConfig event, List<String> errors) {
        if (isBlank(event.getType()) || !VALID_EVENT_TYPES.contains(event.getType())) {
            errors.add("Event type must be one of: " + VALID_EVENT_TYPES);
            return;
        }
        if ("minigame".equals(event.getType())) {
            if (isBlank(event.getMiniGameId())) {
                errors.add("miniGameId must not be empty for minigame events.");
            } else if (!registeredMiniGameIds.contains(event.getMiniGameId())) {
                errors.add("miniGameId is not registered: " + event.getMiniGameId());
            }
        }
        if ("reward".equals(event.getType())) {
            if (isBlank(event.getItemId())) {
                errors.add("itemId must not be empty for reward events.");
            } else if (!registeredItemIds.isEmpty() && !registeredItemIds.contains(event.getItemId())) {
                errors.add("Reward item is not registered: " + event.getItemId());
            }
        }
        if ("battle".equals(event.getType())) {
            validateBattleEvent(event, errors);
        }
        if ("puzzle".equals(event.getType())) {
            validatePuzzleEvent(event, errors);
        }
        if ("setFlag".equals(event.getType()) && isBlank(event.getFlag())) {
            errors.add("flag must not be empty for setFlag events.");
        }
        validateNestedEvents(event.getOnSolved(), errors);
        validateNestedEvents(event.getOnFailed(), errors);
        validateNestedEvents(event.getOnWin(), errors);
        validateNestedEvents(event.getOnLose(), errors);
    }

    private void validateNestedEvents(List<CustomEventConfig> events, List<String> errors) {
        if (events == null) {
            return;
        }
        for (CustomEventConfig event : events) {
            validateEvent(event, errors);
        }
    }

    private void validateBattleEvent(CustomEventConfig event, List<String> errors) {
        CustomEnemyConfig enemy = event.getEnemy();
        if (enemy == null) {
            errors.add("enemy must be provided for battle events.");
            return;
        }
        if ("legacy_boss".equals(enemy.getSource())) {
            return;
        }
        if (enemy.getMaxHp() <= 0) {
            errors.add("Enemy maxHp must be greater than 0.");
        }
        if (enemy.getAttack() < 0) {
            errors.add("Enemy attack must not be negative.");
        }
        if (enemy.getDefense() < 0) {
            errors.add("Enemy defense must not be negative.");
        }
        if (enemy.getDiceBonus() < 0) {
            errors.add("Enemy diceBonus must not be negative.");
        }
        if (isBlank(enemy.getName())) {
            errors.add("Enemy name must not be empty.");
        }
    }

    private void validatePuzzleEvent(CustomEventConfig event, List<String> errors) {
        if (isBlank(event.getId())) {
            errors.add("Puzzle id must not be empty.");
        }
        if (isBlank(event.getPrompt())) {
            errors.add("Puzzle prompt must not be empty.");
        }
        boolean hasSingleAnswer = !isBlank(event.getAnswer());
        boolean hasMultipleAnswers = event.getAnswers() != null && event.getAnswers().stream().anyMatch(answer -> !isBlank(answer));
        if (!hasSingleAnswer && !hasMultipleAnswers) {
            errors.add("Puzzle answer or answers must be provided.");
        }
        if (event.getMaxAttempts() != null && event.getMaxAttempts() <= 0) {
            errors.add("Puzzle maxAttempts must be greater than 0.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
