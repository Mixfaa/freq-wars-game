package com.mixfa.freq_wars.api.model;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TickTimer {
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

    public static TickTimer of(int ticks) {
        return new TickTimer(new TickDuration(ticks));
    }

    public static TickTimer ofSeconds(float seconds) {
        return new TickTimer(new TickDuration((int) (seconds * (1 / 60))));
    }

    private static final TickDuration defaultDuration = new TickDuration(120);

    public static TickTimer defaultTimer() {
        return new TickTimer(defaultDuration);
    }

}
