package models;

public class Session {
    private final String sessionId;
    private final int employeeId;
    private final long expiresAt;

    public Session(String sessionId, int employeeId, long expiresAt) {
        this.sessionId = sessionId;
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
