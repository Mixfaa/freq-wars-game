package com.mixfa.freq_wars.internal.logic.statistics;

import java.util.Arrays;

/** One primitive sample per completed interval. Pending changes never affect published values. */
public final class RollingMetric {
    private final long[] samples;
    private int cursor, size;
    private long pending, sum;

    public RollingMetric(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Expected positive sample count");
        samples = new long[capacity];
    }

    public void add(long value) { pending += value; }

    public void commit() {
        sum += pending - samples[cursor];
        samples[cursor] = pending;
        pending = 0;
        cursor = (cursor + 1) % samples.length;
        if (size < samples.length) size++;
    }

    public int size() { return size; }
    public long latest() { return size == 0 ? 0 : samples[(cursor + samples.length - 1) % samples.length]; }
    public double average() { return size == 0 ? 0 : (double) sum / size; }

    public long peak() {
        if (size == 0) return 0;
        long peak = samples[0];
        for (int i = 1; i < size; i++) peak = Math.max(peak, samples[i]);
        return peak;
    }

    /** Newest samples in chronological order, padded on the left for a fixed-width plot. */
    public void history(float[] destination, float scale) {
        int count = Math.min(size, destination.length);
        Arrays.fill(destination, 0, destination.length - count, 0f);
        int start = cursor + samples.length - count;
        for (int i = 0; i < count; i++)
            destination[destination.length - count + i] = samples[(start + i) % samples.length] * scale;
    }

    public void reset() {
        Arrays.fill(samples, 0);
        cursor = size = 0;
        pending = sum = 0;
    }
}
