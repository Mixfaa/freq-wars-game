package com.mixfa.freq_wars.internal.logic.ui.window;

import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;

public interface SettingsWindow {
    boolean render();

    String title();

    default int windowFlags() {
        return ImGuiWindowFlags.AlwaysAutoResize;
    }

    default void onClose() {
    }

    ImBoolean opened();

    abstract class Impl implements SettingsWindow {
        private final String title;
        private final ImBoolean opened = new ImBoolean(true);

        protected Impl(String title) {
            this.title = title;
        }

        @Override
        public ImBoolean opened() {
            return opened;
        }

        @Override
        public String title() {
            return title;
        }
    }
}
