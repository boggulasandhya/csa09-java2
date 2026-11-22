package edu.simats.persistence.util;

/**
 * High-precision benchmarking timer and memory measurement utility.
 * Uses System.nanoTime() and Runtime memory delta.
 */
public final class BenchmarkingTimer {

    private long startNano;
    private long endNano;
    private long startMemory;
    private long endMemory;

    public void start() {
        System.gc(); // Suggest GC to stabilize memory measurement
        this.startMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        this.startNano = System.nanoTime();
    }

    public void stop() {
        this.endNano = System.nanoTime();
        this.endMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
    }

    public long getElapsedNanos() {
        return endNano - startNano;
    }

    public double getElapsedMillis() {
        return (endNano - startNano) / 1_000_000.0;
    }

    public double getElapsedSeconds() {
        return (endNano - startNano) / 1_000_000_000.0;
    }

    public long getMemoryDeltaBytes() {
        return Math.max(0, endMemory - startMemory);
    }

    public double getMemoryDeltaMB() {
        return getMemoryDeltaBytes() / (1024.0 * 1024.0);
    }

    @Override
    public String toString() {
        return String.format("Execution Time: %.3f ms (%.4f s) | Memory Delta: %.2f MB",
                getElapsedMillis(), getElapsedSeconds(), getMemoryDeltaMB());
    }
}
