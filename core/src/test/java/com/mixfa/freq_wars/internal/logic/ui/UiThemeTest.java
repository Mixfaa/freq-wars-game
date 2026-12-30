package com.mixfa.freq_wars.internal.logic.ui;

import imgui.ImGui;
import imgui.flag.ImGuiCol;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class UiThemeTest {
    @Test
    void everyThemeHasUniqueIdMetadataAndSwatches() {
        var ids = new HashSet<String>();
        assertTrue(UiTheme.values().length >= 5, "Expected several UI themes");
        for (var theme : UiTheme.values()) {
            assertFalse(theme.id().isBlank());
            assertFalse(theme.displayName().isBlank());
            assertFalse(theme.description().isBlank());
            assertTrue(ids.add(theme.id()), "Duplicate theme id: " + theme.id());
            assertEquals(5, theme.previewSwatchesRgb().length);
            assertEquals(theme, UiTheme.fromId(theme.id()));
            assertEquals(theme, UiTheme.fromId(theme.id().toUpperCase()));
            assertEquals(theme, UiTheme.fromId(theme.name()));
        }
        assertEquals(UiTheme.CYBER, UiTheme.fromId(null));
        assertEquals(UiTheme.CYBER, UiTheme.fromId(""));
        assertEquals(UiTheme.CYBER, UiTheme.fromId("non-existent-theme"));
    }

    @Test
    void applyingThemesUpdatesStyleAndSwitchesCleanly() {
        ImGui.createContext();
        try {
            var style = ImGui.getStyle();

            for (var theme : UiTheme.values()) {
                theme.apply(style);
                var windowBg = style.getColor(ImGuiCol.WindowBg);
                int expectedRgb = theme.spec().windowBg();
                assertEquals(((expectedRgb >> 16) & 255) / 255f, windowBg.x, 0.01f, theme.id() + " WindowBg.r");
                assertEquals(((expectedRgb >> 8) & 255) / 255f, windowBg.y, 0.01f, theme.id() + " WindowBg.g");
                assertEquals((expectedRgb & 255) / 255f, windowBg.z, 0.01f, theme.id() + " WindowBg.b");
                assertEquals(theme.spec().windowRounding(), style.getWindowRounding(), 0.001f);
                assertEquals(theme.spec().frameRounding(), style.getFrameRounding(), 0.001f);
            }

            // Switching from a rounded light theme back to Cyber restores exact Cyber geometry and colors.
            UiTheme.PAPER_LIGHT.apply(style);
            assertEquals(4f, style.getWindowRounding(), 0.001f);
            CyberTheme.apply();
            assertEquals(0f, style.getWindowRounding(), 0.001f);
            assertEquals(2f, style.getFrameRounding(), 0.001f);
            var cyberBorder = style.getColor(ImGuiCol.Border);
            assertEquals(0f, cyberBorder.x, 0.01f);
            assertEquals(0xC8 / 255f, cyberBorder.y, 0.01f);
            assertEquals(0xE8 / 255f, cyberBorder.z, 0.01f);
        } finally {
            ImGui.destroyContext();
        }
    }
}
