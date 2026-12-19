package utils;

import java.security.SecureRandom;
import java.util.Base64;

public class IdUtils {
    private static final SecureRandom secureRandom = new SecureRandom();

    public static String generateSessionId() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }
}
