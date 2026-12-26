package com.mixfa.freq_wars.internal.logic.ui.window;


import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;

import java.util.*;

public final class SettingsWindowManager {
    private final Deque<SettingsWindow> settingsWindows = new ArrayDeque<>();

    public void render() {
        var iter = settingsWindows.iterator();

        while (iter.hasNext()) {
            var settingsWindow = iter.next();
            ImGui.begin(settingsWindow.title(), settingsWindow.opened(), settingsWindow.windowFlags());
            try {
                if (settingsWindow.render()) {
                    settingsWindow.onClose();
                    iter.remove();
                }
            } catch (Exception e) {
                Utils.dispatchException(e, null);
                iter.remove();
            } finally {
                ImGui.end();
            }

            if (!settingsWindow.opened().get())
                iter.remove();
        }
    }

    public void showSettingsWindow(SettingsWindow settingsWindow) {
        settingsWindows.addLast(settingsWindow);
    }

    public void closeSettingsWindow(SettingsWindow settingsWindow) {
        settingsWindows.remove(settingsWindow);
    }
}
