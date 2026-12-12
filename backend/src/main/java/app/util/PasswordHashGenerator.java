
package app.util;

import org.springframework.security.crypto.password.PasswordEncoder;

public class PasswordHashGenerator {

    private PasswordHashGenerator() {
        // Utility class
    }

    public static String generateHash(
            String rawPassword,
            PasswordEncoder passwordEncoder) {

        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException(
                    "Password cannot be empty");
        }

        return passwordEncoder.encode(rawPassword);
    }

    public static boolean verifyPassword(
            String rawPassword,
            String encodedPassword,
            PasswordEncoder passwordEncoder) {

        if (rawPassword == null || encodedPassword == null) {
            return false;
        }

        return passwordEncoder.matches(
                rawPassword, encodedPassword);
    }
}
