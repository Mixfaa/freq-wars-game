package com.mixfa.freq_wars.internal.logic.core;

import com.mixfa.freq_wars.internal.logic.statistics.RollingMetric;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RollingMetricTest {
    @Test
    void snapshotsExcludePartialSamplesAndEvictTheOldest() {
        var metric = new RollingMetric(3);
        metric.add(4);
        metric.add(6);
        assertEquals(0, metric.latest());
        metric.commit();
        var plot = new float[4];
        metric.history(plot, .5f);
        assertArrayEquals(new float[]{0, 0, 0, 5}, plot);
        for (int sample : new int[]{3, 5, 1}) {
            metric.add(sample);
            metric.commit();
        }
        assertEquals(1, metric.latest());
        assertEquals(3, metric.average());
        assertEquals(5, metric.peak());
        metric.history(plot, 1);
        assertArrayEquals(new float[]{0, 3, 5, 1}, plot);
        metric.reset();
        metric.history(plot, 1);
        assertArrayEquals(new float[4], plot);
    }
}
