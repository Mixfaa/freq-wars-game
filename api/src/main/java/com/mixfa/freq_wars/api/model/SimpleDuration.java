package com.mixfa.freq_wars.api.model;

import java.time.Duration;

public record SimpleDuration(
        float time
) {
    public SimpleDuration(Duration duration) {
        this(duration.toMillis() / 1000.f);
    }

    public static SimpleDuration ofTicks(int ticks) {
        return new SimpleDuration(ticks * 0.1f);
    }

    private static final SimpleDuration DEFAULT_DURATION = new SimpleDuration(Duration.ofSeconds(2));

    public static SimpleDuration defaultDuration() {
        return DEFAULT_DURATION;
    }
}
