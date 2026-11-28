package com.alexu.hashcracker.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CandidateGeneratorTest {
    @Test
    void indexZeroProducesAllFirstCharacters() {
        assertEquals("aaaaa", CandidateGenerator.indexToString(
                0, "abcdefghijklmnopqrstuvwxyz0123456789", 5));
    }

    @Test
    void largestSmallSearchIndexProducesTheLastCandidate() {
        assertEquals("bbb", CandidateGenerator.indexToString(7, "ab", 3));
    }

    @Test
    void everyIndexInSmallSearchSpaceProducesOneUniqueCandidate() {
        Set<String> candidates = new HashSet<>();

        for (long index = 0; index < 8; index++) {
            candidates.add(CandidateGenerator.indexToString(index, "ab", 3));
        }

        assertEquals(Set.of("aaa", "aab", "aba", "abb", "baa", "bab", "bba", "bbb"), candidates);
    }

    @Test
    void supportsLongIndicesAboveIntegerRange() {
        assertEquals("b" + "a".repeat(31),
                CandidateGenerator.indexToString(2_147_483_648L, "ab", 32));
        assertEquals("z9x2a", CandidateGenerator.indexToString(
                43_654_176L, "abcdefghijklmnopqrstuvwxyz0123456789", 5));
    }

    @Test
    void rejectsNegativeAndOutOfRangeIndices() {
        assertThrows(IllegalArgumentException.class,
                () -> CandidateGenerator.indexToString(-1, "ab", 3));
        assertThrows(IllegalArgumentException.class,
                () -> CandidateGenerator.indexToString(8, "ab", 3));
    }
}
