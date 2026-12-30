package com.mixfa.freq_wars.internal.ui;

import com.mixfa.freq_wars.internal.logic.ui.UiTheme;
import com.mixfa.freq_wars.internal.settings.GameSettings;
import imgui.ImGui;
import imgui.type.ImInt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class GameSettingsMenuTest {
    @Test
    void rendersAppearanceTabHeadlesslyAcrossAllThemes(@TempDir Path tempDir) {
        ImGui.createContext();
        try {
            var io = ImGui.getIO();
            io.setIniFilename(null);
            io.setDisplaySize(1024, 768);
            io.getFonts().getTexDataAsRGBA32(new ImInt(), new ImInt());

            var settings = GameSettings.load(tempDir.resolve("settings.json"));
            var menu = new GameSettingsMenu(settings);

            for (var theme : UiTheme.values()) {
                settings.setTheme(theme);
                settings.apply();

                ImGui.newFrame();
                assertFalse(menu.render(), "Settings menu should stay open for theme " + theme.id());
                ImGui.render();
                assertTrue(ImGui.getDrawData().getTotalVtxCount() > 0,
                    "Expected rendered geometry for theme " + theme.id());
            }
        } finally {
            ImGui.destroyContext();
        }
    }
}
