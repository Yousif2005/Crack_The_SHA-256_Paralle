package com.alexu.hashcracker.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class SearchEngine {
    private static final int CANCELLATION_CHECK_INTERVAL = 1_000;

    private final String targetHash;
    private final String charset;
    private final int passwordLength;
    private final int threadCount;
    private final long searchSpaceSize;

    public SearchEngine(String targetHash, String charset, int passwordLength) {
        this(targetHash, charset, passwordLength, Runtime.getRuntime().availableProcessors());
    }

    public SearchEngine(String targetHash, String charset, int passwordLength, int threadCount) {
        this.targetHash = Objects.requireNonNull(targetHash, "targetHash");
        this.charset = Objects.requireNonNull(charset, "charset");
        if (charset.isEmpty()) {
            throw new IllegalArgumentException("charset must not be empty");
        }
        if (passwordLength < 0) {
            throw new IllegalArgumentException("passwordLength must not be negative");
        }
        if (threadCount <= 0) {
            throw new IllegalArgumentException("threadCount must be greater than zero");
        }

        this.passwordLength = passwordLength;
        this.threadCount = threadCount;
        this.searchSpaceSize = calculateSearchSpaceSize(charset.length(), passwordLength);
    }

    public Optional<String> search() {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        AtomicBoolean found = new AtomicBoolean(false);
        AtomicReference<String> result = new AtomicReference<>();
        List<Future<?>> futures = new ArrayList<>(threadCount);
        long chunkSize = searchSpaceSize / threadCount;

        try {
            for (int threadIndex = 0; threadIndex < threadCount; threadIndex++) {
                long start = (long) threadIndex * chunkSize;
                long end = threadIndex == threadCount - 1
                        ? searchSpaceSize
                        : start + chunkSize;

                futures.add(executor.submit(() -> searchRange(start, end, found, result)));
            }

            for (Future<?> future : futures) {
                future.get();
            }
        } catch (InterruptedException exception) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Search was interrupted", exception);
        } catch (ExecutionException exception) {
            executor.shutdownNow();
            throw new IllegalStateException("A search task failed", exception.getCause());
        } finally {
            executor.shutdown();
        }

        return Optional.ofNullable(result.get());
    }

    private void searchRange(
            long start,
            long end,
            AtomicBoolean found,
            AtomicReference<String> result) {
        int iterationsSinceCheck = 0;

        for (long index = start; index < end; index++) {
            if (iterationsSinceCheck == 0) {
                if (found.get() || Thread.currentThread().isInterrupted()) {
                    return;
                }
            }

            String candidate = CandidateGenerator.indexToString(index, charset, passwordLength);
            String candidateHash = HashUtils.sha256(candidate);
            if (HashUtils.matches(candidateHash, targetHash)) {
                result.compareAndSet(null, candidate);
                found.set(true);
                return;
            }

            iterationsSinceCheck++;
            if (iterationsSinceCheck == CANCELLATION_CHECK_INTERVAL) {
                iterationsSinceCheck = 0;
            }
        }
    }

    private static long calculateSearchSpaceSize(int charsetSize, int passwordLength) {
        long size = 1;
        for (int position = 0; position < passwordLength; position++) {
            if (size > Long.MAX_VALUE / charsetSize) {
                throw new IllegalArgumentException(
                        "Search space exceeds Long.MAX_VALUE for the given charset and password length");
            }
            size *= charsetSize;
        }
        return size;
    }
}
