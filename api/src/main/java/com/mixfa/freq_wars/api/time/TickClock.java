package com.mixfa.freq_wars.api.time;

import com.mixfa.freq_wars.api.core.GameConstants;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@RequiredArgsConstructor
@Getter
@Accessors(fluent = true)
public class TickClock {
    private final int tickDuration;
    private int ticks = 0;

    public boolean update() {
        ++ticks;
        if (ticks >= tickDuration) {
            ticks = 0;
            return true;
        }

        return false;
    }

    public void reset() {
        ticks = 0;
    }

    public static TickClock of(int ticks) {
        return new TickClock(ticks);
    }

    public static TickClock ofSeconds(float seconds) {
        return new TickClock(((int) (seconds * GameConstants.TICKS_PER_SECOND)));
    }

    public static final int duration2sec = 2 * GameConstants.TICKS_PER_SECOND;
    public static TickClock default2secTimer() {
        return new TickClock(duration2sec);
    }
}