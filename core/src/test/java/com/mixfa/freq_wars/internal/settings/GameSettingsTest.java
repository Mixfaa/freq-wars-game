package com.mixfa.freq_wars.internal.settings;

import com.mixfa.freq_wars.internal.logic.ui.UiTheme;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class GameSettingsTest {
    @Test
    void defaultsWhenFileIsMissing(@TempDir Path tempDir) {
        var settings = GameSettings.load(tempDir.resolve("settings.json"));
        assertEquals(UiTheme.CYBER, settings.theme());
    }

    @Test
    void savesAndReloadsSelectedTheme(@TempDir Path tempDir) {
        var file = tempDir.resolve("nested/settings.json");
        var settings = GameSettings.load(file);
        settings.setTheme(UiTheme.NORDIC_SLATE);

        assertTrue(Files.isRegularFile(file));
        var reloaded = GameSettings.load(file);
        assertEquals(UiTheme.NORDIC_SLATE, reloaded.theme());

        reloaded.resetToDefaults();
        assertEquals(UiTheme.CYBER, GameSettings.load(file).theme());
    }

    @Test
    void fallsBackGracefullyOnCorruptOrUnknownTheme(@TempDir Path tempDir) throws Exception {
        var corrupt = tempDir.resolve("corrupt.json");
        Files.writeString(corrupt, "{ not valid json");
        assertEquals(UiTheme.CYBER, GameSettings.load(corrupt).theme());

        var unknown = tempDir.resolve("unknown.json");
        Files.writeString(unknown, "{\"theme\":\"future-theme\",\"extraField\":123}");
        assertEquals(UiTheme.CYBER, GameSettings.load(unknown).theme());
    }
}
