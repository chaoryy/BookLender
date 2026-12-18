package service;

import models.Session;
import utils.IdUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SessionService {
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public String createSession(int employeeId) {
        String sessionId = IdUtils.makeCode(String.valueOf(employeeId));
        long expiresAt = Instant.now().toEpochMilli() + 600_000;
        sessions.put(sessionId, new Session(sessionId, employeeId,expiresAt));
        return sessionId;
    }

    public Integer getEmployeeId(String sessionId) {
        Session session = sessions.get(sessionId);
        if (session == null) {
            return null;
        }
        long now = Instant.now().toEpochMilli();
        if (now >= session.getExpiresAt()) {
            removeSession(sessionId);
            return null;
        }
        return session.getEmployeeId();
    }

    public void removeSession(String sessionId) {
        sessions.remove(sessionId);
    }
}
