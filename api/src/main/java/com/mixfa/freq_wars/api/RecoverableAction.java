package com.mixfa.freq_wars.api;

import com.mixfa.freq_wars.api.core.GameCtx;

public record RecoverableAction(String caption, Runnable action) {
    public void runSafe() {
        try {
            action.run();
        } catch (Exception e) {
            GameCtx.logger().logException(e);
        }
    }
}