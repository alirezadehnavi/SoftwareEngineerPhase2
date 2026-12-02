package org.example.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/** SHA-256 with a random salt. Plain passwords are never saved. */
public class Sha256PasswordEncoder implements PasswordEncoder {

    private static final int SALT_LENGTH = 16;
    private static final String SEPARATOR = ":";

    private final SecureRandom random = new SecureRandom();

    // result is "salt:hash"
    @Override
    public String encode(String rawPassword) {
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        String saltText = HexFormat.of().formatHex(salt);
        return saltText + SEPARATOR + hash(saltText, rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, String encodedPassword) {
        String[] parts = encodedPassword.split(SEPARATOR);
        String saltText = parts[0];
        String expectedHash = parts[1];
        return hash(saltText, rawPassword).equals(expectedHash);
    }

    private String hash(String saltText, String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(
                    (saltText + rawPassword).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not supported", e);
        }
    }
}
