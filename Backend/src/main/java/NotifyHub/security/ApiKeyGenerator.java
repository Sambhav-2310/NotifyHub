package NotifyHub.security;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

@Component
public class ApiKeyGenerator {

    private static final SecureRandom SECURE_RANDOM =
            new SecureRandom();

    private static final String KEY_PREFIX = "nh_";

    private static final int KEY_LENGTH = 32;

    private static final int DISPLAY_PREFIX_LENGTH = 11;

    // Generate a secure API key
    public String generateApiKey() {

        byte[] randomBytes = new byte[KEY_LENGTH];

        SECURE_RANDOM.nextBytes(randomBytes);

        return KEY_PREFIX + Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    // Generate SHA-256 hash
    public String hashApiKey(String apiKey) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    apiKey.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable", e);
        }
    }

    // Extract display prefix
    public String extractKeyPrefix(String apiKey) {

        return apiKey.substring(
                0, DISPLAY_PREFIX_LENGTH);
    }
}