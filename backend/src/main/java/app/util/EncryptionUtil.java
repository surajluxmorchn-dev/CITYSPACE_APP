package app.util;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class EncryptionUtil {

    private static final String ALGORITHM = "AES/GCM/NoPadding";

    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;
    private static final int KEY_LENGTH = 32;

    @Value("${app.security.encryption-key}")
    private String encryptionKey;

    private SecretKeySpec secretKey;

    private final SecureRandom secureRandom = new SecureRandom();

    // ==========================================
    // INITIALIZE ENCRYPTION KEY
    // ==========================================

    @PostConstruct
    public void initialize() {

        if (encryptionKey == null || encryptionKey.isBlank()) {
            throw new IllegalStateException(
                    "Encryption key is not configured."
            );
        }

        try {

            byte[] keyBytes = Base64.getDecoder()
                    .decode(encryptionKey.trim());

            if (keyBytes.length != KEY_LENGTH) {
                throw new IllegalStateException(
                        "Encryption key must contain exactly 32 bytes."
                );
            }

            secretKey = new SecretKeySpec(keyBytes, "AES");

        } catch (IllegalArgumentException ex) {

            throw new IllegalStateException(
                    "Invalid Base64 encryption key configuration.",
                    ex
            );
        }
    }

    // ==========================================
    // ENCRYPT PAYMENT CREDENTIALS
    // ==========================================

    public String encrypt(String plainText) {

        if (plainText == null || plainText.isBlank()) {
            return plainText;
        }

        try {

            byte[] iv = new byte[IV_LENGTH];

            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            GCMParameterSpec parameterSpec =
                    new GCMParameterSpec(TAG_LENGTH, iv);

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    secretKey,
                    parameterSpec
            );

            byte[] encryptedBytes = cipher.doFinal(
                    plainText.getBytes(StandardCharsets.UTF_8)
            );

            ByteBuffer buffer = ByteBuffer.allocate(
                    iv.length + encryptedBytes.length
            );

            buffer.put(iv);
            buffer.put(encryptedBytes);

            return Base64.getEncoder()
                    .encodeToString(buffer.array());

        } catch (Exception ex) {

            throw new IllegalStateException(
                    "Unable to encrypt payment credentials.",
                    ex
            );
        }
    }

    // ==========================================
    // DECRYPT PAYMENT CREDENTIALS
    // ==========================================

    public String decrypt(String encryptedText) {

        if (encryptedText == null || encryptedText.isBlank()) {
            return encryptedText;
        }

        try {

            byte[] decodedBytes = Base64.getDecoder()
                    .decode(encryptedText);

            if (decodedBytes.length < IV_LENGTH + (TAG_LENGTH / 8)) {

                throw new IllegalArgumentException(
                        "Invalid encrypted credential format."
                );
            }

            ByteBuffer buffer = ByteBuffer.wrap(decodedBytes);

            byte[] iv = new byte[IV_LENGTH];

            buffer.get(iv);

            byte[] encryptedBytes = new byte[buffer.remaining()];

            buffer.get(encryptedBytes);

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            GCMParameterSpec parameterSpec =
                    new GCMParameterSpec(TAG_LENGTH, iv);

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    secretKey,
                    parameterSpec
            );

            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

            return new String(
                    decryptedBytes,
                    StandardCharsets.UTF_8
            );

        } catch (Exception ex) {

            throw new IllegalStateException(
                    "Unable to decrypt payment credentials.",
                    ex
            );
        }
    }
}