package com.mixfa.freq_wars.api.model;

import java.time.Duration;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Timer {
    private float timeElapsed = 0;
    private SimpleDuration simpleDuration;

    public Timer(float seconds) {
        this.simpleDuration = new SimpleDuration(seconds);
    }

    public Timer(SimpleDuration simpleDuration) {
        this.simpleDuration = simpleDuration;
    }

    public Timer(Duration duration) {
        this.simpleDuration = new SimpleDuration(duration);
    }

    public int update(float deltaTime) {
        timeElapsed += deltaTime;

        var timerDuration = simpleDuration == null ? 0 : simpleDuration.time();
        if (timerDuration == 0)
            return 0;

        if (timeElapsed >= timerDuration) {
            var fullCycles = (int) (timeElapsed / timerDuration);
            timeElapsed -= fullCycles * timerDuration;
            return fullCycles;
        }

        return 0;
    }

    public Timer copy() {
        return new Timer(this.simpleDuration);
    }

    public static Timer defaultDurationTimer() {
        return new Timer(SimpleDuration.defaultDuration());
    }
}
