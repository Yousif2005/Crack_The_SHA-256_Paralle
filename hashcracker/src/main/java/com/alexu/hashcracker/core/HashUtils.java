package com.alexu.hashcracker.core;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;

public final class HashUtils {
    private HashUtils() {
    }

    public static String sha256(String input) {
        Objects.requireNonNull(input, "input");
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    public static boolean matches(String candidateHash, String targetHash) {
        Objects.requireNonNull(candidateHash, "candidateHash");
        Objects.requireNonNull(targetHash, "targetHash");
        return candidateHash.toLowerCase(Locale.ROOT).equals(targetHash.toLowerCase(Locale.ROOT));
    }
}
