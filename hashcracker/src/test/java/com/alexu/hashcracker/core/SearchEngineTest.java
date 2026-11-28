package com.alexu.hashcracker.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SearchEngineTest {
    private static final String CHARSET = "abcdefghijklmnopqrstuvwxyz0123456789";

    // SHA-256 of a target that does not exist in the search space:
    // a syntactically valid 64-hex-char hash, chosen so no candidate matches.
    private static final String NON_EXISTENT_HASH =
            "0000000000000000000000000000000000000000000000000000000000000000"
                    .substring(0, 64);

    @Test
    void findsTheLowerBoundCandidate() {
        assertEquals(Optional.of("aaaaa"), search(
                "ed968e840d10d2d313a870bc131a4e2c311d7ad09bdf32b3418147221f51a6e2",
                4));
    }

    @Test
    void findsTheMediumRunCandidateWithOneAndMultipleThreads() {
        String targetHash =
                "4bb69746315810346f5e4262a0c4e3bc5ee6e609625c9afee2b32b9e06fbd75f";

        assertEquals(Optional.of("z9x2a"), search(targetHash, 1));
        assertEquals(Optional.of("z9x2a"), search(targetHash, 4));
    }

    @Test
    void findsTheUpperBoundCandidate() {
        assertEquals(Optional.of("99999"), search(
                "fd5f56b40a79a385708428e7b32ab996a681080a166a2206e750eb4819186145",
                4));
    }

    @Test
    void exhaustionReturnsEmptyWithoutHanging() {
        assertTimeoutPreemptively(Duration.ofSeconds(90), () ->
                assertEquals(Optional.empty(), search(NON_EXISTENT_HASH, 4)));
    }

    @Test
    void smallSearchSpaceExhaustsCleanly() {
        assertEquals(Optional.empty(), new SearchEngine(
                NON_EXISTENT_HASH,
                "ab",
                3,
                4).search());
    }

    @Test
    void threadsExitCleanlyWhenAnotherThreadFindsTheCandidate() {
        String candidate = "b".repeat(20);

        assertEquals(Optional.of(candidate), new SearchEngine(
                HashUtils.sha256(candidate), "ab", candidate.length(), 4).search());
    }

    @Test
    void rejectsSearchSpacesThatOverflowLong() {
        assertThrows(IllegalArgumentException.class,
                () -> new SearchEngine(
                        NON_EXISTENT_HASH, CHARSET, 13, 1));
    }

    private static Optional<String> search(String targetHash, int threadCount) {
        return new SearchEngine(targetHash, CHARSET, 5, threadCount).search();
    }
}
