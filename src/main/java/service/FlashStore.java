package service;

import models.FlashMessage;

import java.util.HashMap;
import java.util.Map;

public class FlashStore {
    private final Map<String, FlashMessage> messages = new HashMap<>();

    public void put(String sessionId, String type, String message) {
        if (sessionId == null || sessionId.isBlank()) {
            return;
        }
        messages.put(sessionId, new FlashMessage(type, message));
    }

    public FlashMessage consume(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return null;
        }
        return messages.remove(sessionId);
    }

    public void clear(String sessionId) {
        if (sessionId != null) {
            messages.remove(sessionId);
        }
    }
}
