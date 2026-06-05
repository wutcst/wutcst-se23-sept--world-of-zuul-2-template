package zuul.core;

public class CommandParser {

    public Command parse(String input) {
        String trimmed = input == null ? "" : input.trim();
        if (trimmed.isEmpty()) {
            return new Command("unknown", "");
        }

        String[] parts = trimmed.split("\\s+", 2);
        String verb = normalizeVerb(parts[0]);
        String argument = parts.length > 1 ? parts[1].trim() : "";

        if (verb.startsWith("go ")) {
            return new Command("go", verb.substring(3));
        }

        if ("go".equals(verb) && argument.isEmpty()) {
            return new Command("unknown", "");
        }

        return new Command(verb, argument);
    }

    private String normalizeVerb(String rawVerb) {
        String verb = rawVerb.toLowerCase();
        return switch (verb) {
            case "n", "north", "北" -> "go north";
            case "s", "south", "南" -> "go south";
            case "e", "east", "东" -> "go east";
            case "w", "west", "西" -> "go west";
            case "u", "up", "上" -> "go up";
            case "d", "down", "下" -> "go down";
            case "look", "l", "查看" -> "look";
            case "inventory", "inv", "i", "bag", "背包" -> "inventory";
            case "status", "状态" -> "status";
            case "inspect", "检查" -> "inspect";
            case "read", "阅读" -> "read";
            case "answer", "回答" -> "answer";
            case "use", "使用" -> "use";
            case "clues", "线索" -> "clues";
            case "flags" -> "flags";
            case "choices" -> "choices";
            case "choose" -> "choose";
            case "custom" -> "custom";
            case "save" -> "save";
            case "load" -> "load";
            case "saves" -> "saves";
            case "delete" -> "delete";
            case "reset" -> "reset";
            case "help", "h", "帮助" -> "help";
            case "quit", "exit", "q", "退出" -> "quit";
            default -> verb;
        };
    }
}
