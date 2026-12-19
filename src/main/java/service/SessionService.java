package service;

import models.Session;
import utils.IdUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SessionService {
    private static final long SESSION_DURATION_MS = Duration.ofMinutes(10).toMillis();
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public String createSession(int employeeId) {
        String sessionId = IdUtils.generateSessionId();
        long expiresAt = Instant.now().toEpochMilli() + SESSION_DURATION_MS;
        sessions.put(sessionId, new Session(sessionId, employeeId,expiresAt));
        return sessionId;
    }

    public Integer getEmployeeId(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return null;
        }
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
        if (sessionId != null) {
            sessions.remove(sessionId);
        }
    }


}
