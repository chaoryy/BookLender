package models;

import java.util.Objects;

public class Session {
    private final String sessionId;
    private final int employeeId;
    private final long expiresAt;

    public Session(String sessionId, int employeeId, long expiresAt) throws IllegalArgumentException{
        this.sessionId = Objects.requireNonNull(sessionId);

        if (sessionId.isBlank()) {
            throw new IllegalArgumentException("Session ID cannot be blank");
        }

        if (employeeId <= 0) {
            throw new IllegalArgumentException("Invalid employee ID");
        }

        this.employeeId = employeeId;
        this.expiresAt = expiresAt;
    }

    public String getSessionId() {
        return sessionId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public long getExpiresAt() {
        return expiresAt;
    }
}
