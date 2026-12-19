package models;

import java.util.Objects;

public class Cookie {
    private final String name;
    private final String value;
    private Integer maxAge;
    private boolean httpOnly;
    private String path = "/";

    public Cookie(String name, String value) {
        Objects.requireNonNull(name);
        Objects.requireNonNull(value);
        if (name.isBlank()) {
            throw new IllegalArgumentException("Cookie name cannot be blank");
        }
        this.name = name.strip();
        this.value = value;
    }

    public static Cookie make(String name, String value) {
        return new Cookie(name, value);
    }

    public void setMaxAge(Integer maxAgeInSeconds) {
        this.maxAge = maxAgeInSeconds;
    }

    public void setHttpOnly(boolean httpOnly) {
        this.httpOnly = httpOnly;
    }

    public String getValue() { return value; }
    public Integer getMaxAge() { return maxAge; }
    public String getName() { return name; }
    public boolean isHttpOnly() { return httpOnly; }

    public String toHeaderValue() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(name).append("=").append(value);
        if (maxAge != null) {
            stringBuilder.append("; Max-Age").append("=").append(maxAge);
        }
        if (httpOnly) {
            stringBuilder.append("; HttpOnly");
        }
        if (path != null) {
            stringBuilder.append("; Path=").append(path);
        }
        return stringBuilder.toString();
    }
}
