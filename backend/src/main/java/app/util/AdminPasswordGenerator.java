
package app.util;

import java.security.SecureRandom;

public class AdminPasswordGenerator {

    private static final String UPPERCASE =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private static final String LOWERCASE =
            "abcdefghijklmnopqrstuvwxyz";

    private static final String NUMBERS =
            "0123456789";

    private static final String SPECIAL =
            "!@#$%^&*()-_=+";

    private static final String ALL_CHARACTERS =
            UPPERCASE + LOWERCASE + NUMBERS + SPECIAL;

    private static final SecureRandom RANDOM =
            new SecureRandom();

    public static String generatePassword(int length) {

        if (length < 8) {
            throw new IllegalArgumentException(
                    "Password length must be at least 8");
        }

        StringBuilder password = new StringBuilder();

        password.append(randomChar(UPPERCASE));
        password.append(randomChar(LOWERCASE));
        password.append(randomChar(NUMBERS));
        password.append(randomChar(SPECIAL));

        while (password.length() < length) {
            password.append(randomChar(ALL_CHARACTERS));
        }

        // Shuffle password characters
        for (int i = password.length() - 1; i > 0; i--) {

            int j = RANDOM.nextInt(i + 1);

            char temp = password.charAt(i);

            password.setCharAt(i, password.charAt(j));
            password.setCharAt(j, temp);
        }

        return password.toString();
    }

    private static char randomChar(String characters) {

        return characters.charAt(
                RANDOM.nextInt(characters.length()));
    }
}
