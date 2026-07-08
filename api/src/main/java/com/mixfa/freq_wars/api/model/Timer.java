package com.mixfa.freq_wars.api.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Duration;


@Getter
@Setter
public class Timer {
    private float timer = 0;
    private SimpleDuration simpleDuration;

    public Timer(SimpleDuration simpleDuration) {
        this.simpleDuration = simpleDuration;
    }

    public Timer(Duration duration) {
        this.simpleDuration = new SimpleDuration(duration);
    }

    public int update(float deltaTime) {
        timer += deltaTime;

        var timerDuration = simpleDuration == null ? 0 : simpleDuration.time();
        if (timerDuration == 0) return 0;

        if (timer >= timerDuration) {
            var fullCycles = (int) (timer / timerDuration);
            timer -= fullCycles * timerDuration;
            return fullCycles;
        }

        return 0;
    }


    public static Timer defaultDurationTimer() {
        return new Timer(SimpleDuration.defaultDuration());
    }
}
