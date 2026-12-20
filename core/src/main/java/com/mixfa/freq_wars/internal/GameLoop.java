package com.mixfa.freq_wars.internal;

import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.api.core.GameConstants;

import java.util.function.Consumer;

/** Runs simulation and drawing sequentially on the LibGDX render thread. */
final class GameLoop {
    private static final double STEP = 1.0 / GameConstants.TICKS_PER_SECOND;
    private static final int MAX_TICKS_PER_FRAME = 8;
    private static final double MAX_FRAME_SECONDS = 0.25;

    private final Engine engine;
    private final Runnable render;
    private final Consumer<Exception> reportError;
    private double accumulator;

    GameLoop(Engine engine, Runnable render, Consumer<Exception> reportError) {
        this.engine = engine;
        this.render = render;
        this.reportError = reportError;
    }

    void frame(float elapsed, boolean paused) {
        if (!paused && Float.isFinite(elapsed) && elapsed > 0) {
            accumulator += Math.min(elapsed, MAX_FRAME_SECONDS);
            int due = (int) (accumulator / STEP);
            // Drop excess whole ticks after a stall, retaining the fractional remainder.
            accumulator -= due * STEP;
            int steps = Math.min(due, MAX_TICKS_PER_FRAME);
            for (int i = 0; i < steps; i++) {
                try {
                    engine.update((float) STEP);
                } catch (Exception e) {
                    reportError.accept(e);
                    break;
                }
            }
        }
        render.run();
    }

    void reset() {
        accumulator = 0;
    }
}
