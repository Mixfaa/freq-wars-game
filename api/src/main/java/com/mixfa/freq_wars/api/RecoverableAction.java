package com.mixfa.freq_wars.api;

import com.mixfa.freq_wars.api.core.GameCtx;

public record RecoverableAction(String caption, Runnable action) {
    public void runSafe() {
        try {
            action.run();
        } catch (Exception e) {
            var logger = GameCtx.logger();
            if (logger != null) logger.logException(e);
            else e.printStackTrace();
        }
    }
}
