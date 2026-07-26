package com.mixfa.freq_wars.api.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TickTimer {
    private final TickDuration duration;
    private long ticks = 0;
    @Getter
    private boolean isActive = false;

    public boolean update() {
        if (!isActive) return false;

        ++ticks;

        if (ticks >= duration.ticks()) {
            reset();
            return true;
        }
        return false;
    }

    public void start() {
        isActive = true;
        ticks = 0;
    }

    public void reset() {
        ticks = 0;
        isActive = false;
    }

    public static TickTimer default2secTimer() {
        return new TickTimer(TickClock.duration2sec);
    }
}
