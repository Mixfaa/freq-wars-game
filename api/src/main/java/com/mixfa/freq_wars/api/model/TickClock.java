package com.mixfa.freq_wars.api.model;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TickClock {
    private final TickDuration tickDuration;
    private int ticks = 0;

    public boolean update() {
        ++ticks;
        if (ticks >= tickDuration.ticks()) {
            ticks = 0;
            return true;
        }

        return false;
    }

    public static TickClock of(int ticks) {
        return new TickClock(new TickDuration(ticks));
    }

    public static TickClock ofSeconds(float seconds) {
        return new TickClock(new TickDuration((int) (seconds * GameConstants.TICKS_PER_SECOND)));
    }

    public static final TickDuration duration2sec = new TickDuration(120);

    public static TickClock default2secTimer() {
        return new TickClock(duration2sec);
    }
}