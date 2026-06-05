package zuul.custom;

import zuul.core.GameContext;
import zuul.event.EventEngine;
import zuul.event.MiniGameEvent;
import zuul.event.RewardEvent;
import zuul.event.StoryEvent;
import zuul.minigame.bridge.MiniGameBridge;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class CustomChapterService {

    private final Path chaptersDirectory;
    private final CustomChapterLoader loader;
    private final CustomChapterValidator validator;
    private final CustomWorldBuilder worldBuilder;
    private final LegacyBossArchive legacyBossArchive;
    private final CustomEventExecutor eventExecutor = new CustomEventExecutor();

    public CustomChapterService(Path chaptersDirectory, CustomChapterLoader loader,
                                CustomChapterValidator validator, CustomWorldBuilder worldBuilder,
                                LegacyBossArchive legacyBossArchive) {
        this.chaptersDirectory = chaptersDirectory;
        this.loader = loader;
        this.validator = validator;
        this.worldBuilder = worldBuilder;
        this.legacyBossArchive = legacyBossArchive;
    }

    public String listChapters() {
        List<Path> chapterFiles = chapterFiles();
        if (chapterFiles.isEmpty()) {
            return "No custom chapters found in " + chaptersDirectory + ".";
        }

        StringBuilder builder = new StringBuilder("Available custom chapters:");
        for (Path path : chapterFiles) {
            try {
                CustomChapterConfig config = loader.load(path);
                builder.append("\n- ").append(config.getChapterId()).append(" - ").append(config.getTitle());
            } catch (IOException ex) {
                builder.append("\n- ").append(path.getFileName()).append(" (cannot read: ").append(ex.getMessage()).append(")");
            }
        }
        return builder.toString();
    }

    public String info(String chapterId) {
        try {
            CustomChapterConfig config = loadById(chapterId);
            return "Custom chapter: " + config.getChapterId()
                    + "\nTitle: " + config.getTitle()
                    + "\nAuthor: " + config.getAuthor()
                    + "\nRooms: " + config.getRooms().size();
        } catch (RuntimeException ex) {
            return ex.getMessage();
        }
    }

    public String validate(String chapterId) {
        try {
            CustomChapterConfig config = loadById(chapterId);
            List<String> errors = validator.validate(config);
            if (errors.isEmpty()) {
                return "Custom chapter validation passed: " + chapterId;
            }
            return "Custom chapter validation failed:\n- " + String.join("\n- ", errors);
        } catch (RuntimeException ex) {
            return ex.getMessage();
        }
    }

    public String play(String chapterId, GameContext context, EventEngine eventEngine, MiniGameBridge miniGameBridge) {
        try {
            CustomChapterConfig config = loadById(chapterId);
            List<String> errors = validator.validate(config);
            if (!errors.isEmpty()) {
                return "Custom chapter validation failed:\n- " + String.join("\n- ", errors);
            }

            CustomChapter chapter = new CustomChapter(config, worldBuilder.build(config));
            registerEvents(config, eventEngine, miniGameBridge);
            context.setWorldMap(chapter.getWorldMap());
            context.setCurrentRoom(chapter.getWorldMap().getStartRoom());
            context.setPhase(zuul.state.GamePhase.CUSTOM);
            return "Loading custom chapter: " + config.getTitle()
                    + "\nAuthor: " + config.getAuthor()
                    + "\nYou ended the loop. Now, begin writing your own chapter.\n"
                    + context.getCurrentRoom().describe();
        } catch (RuntimeException ex) {
            return ex.getMessage();
        }
    }

    private void registerEvents(CustomChapterConfig config, EventEngine eventEngine, MiniGameBridge miniGameBridge) {
        for (CustomRoomConfig room : config.getRooms()) {
            CustomEventConfig event = room.getEvent();
            if (event == null) {
                continue;
            }
            String eventId = worldBuilder.eventId(config, room);
            switch (event.getType()) {
                case "story" -> eventEngine.register(new StoryEvent(eventId, event.getText()));
                case "reward" -> eventEngine.register(new RewardEvent(eventId, event.getItemId(), "Custom reward event."));
                case "minigame" -> eventEngine.register(new MiniGameEvent(
                        eventId,
                        event.getMiniGameId(),
                        event.getDifficulty(),
                        Map.of(),
                        miniGameBridge
                ));
                case "battle" -> eventEngine.register(new CustomBattleEvent(
                        eventId,
                        resolveEnemy(event.getEnemy()),
                        event.getRewardItemId(),
                        event
                ));
                case "puzzle" -> eventEngine.register(new CustomPuzzleEvent(eventId, event));
                case "setFlag" -> eventEngine.register(new InlineCustomEvent(eventId, event, eventExecutor));
                case "ending" -> eventEngine.register(new CustomEndingEvent(eventId, event.getText()));
                default -> {
                    // Validator prevents this branch.
                }
            }
        }
    }

    public CustomEventExecutor getEventExecutor() {
        return eventExecutor;
    }

    public LegacyBossArchive getLegacyBossArchive() {
        return legacyBossArchive;
    }

    private CustomEnemyConfig resolveEnemy(CustomEnemyConfig enemy) {
        if (enemy != null && "legacy_boss".equals(enemy.getSource())) {
            return legacyBossArchive.loadAsEnemy();
        }
        return enemy;
    }

    private CustomChapterConfig loadById(String chapterId) {
        for (Path path : chapterFiles()) {
            try {
                CustomChapterConfig config = loader.load(path);
                if (chapterId.equals(config.getChapterId())) {
                    return config;
                }
            } catch (IOException ex) {
                throw new IllegalArgumentException("Unable to read custom chapter file " + path.getFileName() + ": " + ex.getMessage(), ex);
            }
        }
        throw new IllegalArgumentException("Custom chapter not found: " + chapterId);
    }

    private List<Path> chapterFiles() {
        if (!Files.isDirectory(chaptersDirectory)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.list(chaptersDirectory)) {
            return stream
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .toList();
        } catch (IOException ex) {
            return List.of();
        }
    }
}
