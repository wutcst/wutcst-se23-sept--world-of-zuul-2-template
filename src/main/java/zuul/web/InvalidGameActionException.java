package zuul.web;

public class InvalidGameActionException extends IllegalArgumentException {

    private final String code;
    private final String messageKey;

    public InvalidGameActionException(String code, String messageKey) {
        super(messageKey);
        this.code = code;
        this.messageKey = messageKey;
    }

    public String getCode() {
        return code;
    }

    public String getMessageKey() {
        return messageKey;
    }
}
