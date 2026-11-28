package com.alexu.hashcracker.core;

import java.util.Objects;

public final class CandidateGenerator {
    private CandidateGenerator() {
    }

    public static String indexToString(long index, String charset, int length) {
        Objects.requireNonNull(charset, "charset");
        if (charset.isEmpty()) {
            throw new IllegalArgumentException("charset must not be empty");
        }
        if (length < 0) {
            throw new IllegalArgumentException("length must not be negative");
        }
        if (index < 0) {
            throw new IllegalArgumentException("index must not be negative");
        }

        char[] candidate = new char[length];
        long remaining = index;
        int base = charset.length();

        for (int position = length - 1; position >= 0; position--) {
            int digit = (int) (remaining % base);
            candidate[position] = charset.charAt(digit);
            remaining /= base;
        }

        if (remaining != 0) {
            throw new IllegalArgumentException("index is outside the search space for the given charset and length");
        }

        return new String(candidate);
    }
}
