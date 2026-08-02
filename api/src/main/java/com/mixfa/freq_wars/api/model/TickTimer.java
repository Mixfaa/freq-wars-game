package com.mixfa.freq_wars.api.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;


@Getter
@Setter
@Accessors(fluent = true)
public class TickTimer {
    private int tickDuration;
    private long ticks = 0;
    @Getter
    private boolean isActive = false;

    public TickTimer(int tickDuration) {
        this.tickDuration = tickDuration;
    }

    public boolean update() {
        if (!isActive) return false;

        ++ticks;

        if (ticks >= tickDuration) {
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
