package com.alexu.hashcracker.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HashUtilsTest {
    @Test
    void sha256MatchesTheStandardAbcVector() {
        assertEquals(
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                HashUtils.sha256("abc"));
    }

    @Test
    void sha256ReturnsLowercaseHex() {
        String hash = HashUtils.sha256("lowercase check");

        assertEquals(hash.toLowerCase(java.util.Locale.ROOT), hash);
        assertTrue(hash.matches("[0-9a-f]{64}"));
    }

    @Test
    void matchesComparesHexWithoutCaseSensitivity() {
        assertTrue(HashUtils.matches("ABCD", "abcd"));
        assertFalse(HashUtils.matches("abcd", "abce"));
    }
}
