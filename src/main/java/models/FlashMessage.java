package models;

public final class FlashMessage {
    private final String type;
    private final String message;

    public FlashMessage(String type, String text) {
        this.type = type;
        this.message = text;
    }

    public String getType() {
        return type;

    }
    public String getMessage() {
        return message;
    }
}
