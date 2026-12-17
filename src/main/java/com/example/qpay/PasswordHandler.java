package com.example.qpay;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordHandler {

    private static final int ITERATIONS = 120000;

    public static String hashPassword(String password) {

        if (password == null || password.length() < 8
                || password.length() > 64 || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Password must contain 8 to 64 characters.");
        }

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        byte[] hash = generateHash(password, salt);

        return HexFormat.of().formatHex(salt) + ":"
                + HexFormat.of().formatHex(hash);
    }

    private static byte[] generateHash(String password, byte[] salt) {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, ITERATIONS, 256);

        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Password processing failed.", e);

        } finally {
            spec.clearPassword();
        }
    }

    public static boolean verifyPassword(String password, String storedHash) {

        if (password == null || storedHash == null
                || password.length() > 64) {
            return false;
        }

        String[] parts = storedHash.split(":");

        if (parts.length != 2) {
            return false;
        }

        try {
            byte[] salt = HexFormat.of().parseHex(parts[0]);
            byte[] originalHash = HexFormat.of().parseHex(parts[1]);

            byte[] enteredHash = generateHash(password, salt);

            return MessageDigest.isEqual(originalHash, enteredHash);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}