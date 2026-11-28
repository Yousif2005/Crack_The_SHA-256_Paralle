package com.alexu.hashcracker.core;

import java.util.Optional;

public final class BenchmarkRunner {
    // private static final String CHARSET = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final String CHARSET = "aaaaa";
    private static final String TARGET_HASH =
            "ed968e840d10d2d313a870bc131a4e2c311d7ad09bdf32b3418147221f51a6e2";
   
    // private static final String TARGET_HASH =
    //         "4bb69746315810346f5e4262a0c4e3bc5ee6e609625c9afee2b32b9e06fbd75f";
    private static final int PASSWORD_LENGTH = 5;

    private BenchmarkRunner() {
    }

    public static void main(String[] args) {
        runBenchmark(1);
        runBenchmark(Runtime.getRuntime().availableProcessors());
    }

    private static void runBenchmark(int threadCount) {
        long startedAt = System.nanoTime();
        Optional<String> result = new SearchEngine(
                TARGET_HASH, CHARSET, PASSWORD_LENGTH, threadCount).search();
        long elapsedMillis = (System.nanoTime() - startedAt) / 1_000_000;

        System.out.printf(
                "%d thread(s): result=%s, elapsed=%d ms%n",
                threadCount,
                result.orElse("not found"),
                elapsedMillis);
    }
}
