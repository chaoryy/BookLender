package utils;

import com.sun.net.httpserver.HttpExchange;
import models.Cookie;

import java.util.List;

public class CookieUtils {
    public static String getSessionId(HttpExchange exchange, String name) {
        List<String> headers = exchange.getRequestHeaders().get("Cookie");

        if (headers == null || headers.isEmpty()) {
            return null;
        }

        for (String header : headers) {
            String[] cookies = header.split(";");
            for (String cookie : cookies) {
                String[] parts = cookie.trim().split("=", 2);
                String cookieName = parts[0].trim();
                if (parts.length == 2 && name.contentEquals(parts[0])) {
                    return parts[1];
                }
            }
        }
        return null;
    }

    public static void addCookie(HttpExchange exchange, Cookie cookie) {
        exchange.getResponseHeaders().add("Set-Cookie", cookie.toHeaderValue());
    }

}
