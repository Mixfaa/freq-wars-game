package com.mixfa.freq_wars.internal.settings;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mixfa.freq_wars.internal.logic.ui.UiTheme;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Slf4j
public final class GameSettings {
    public static final Path DEFAULT_PATH = Path.of("settings.json");
    private static final ObjectMapper MAPPER = new ObjectMapper()
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private final Path filePath;
    private UiTheme theme;

    private GameSettings(Path filePath, UiTheme theme) {
        this.filePath = filePath;
        this.theme = theme == null ? UiTheme.CYBER : theme;
    }

    public static GameSettings load() {
        return load(DEFAULT_PATH);
    }

    public static GameSettings load(Path path) {
        if (Files.isRegularFile(path)) {
            try {
                var dto = MAPPER.readValue(path.toFile(), SettingsFile.class);
                var theme = dto != null ? UiTheme.fromId(dto.theme) : UiTheme.CYBER;
                return new GameSettings(path, theme);
            } catch (Exception ex) {
                log.warn("Failed to load settings from {}, falling back to defaults", path, ex);
            }
        }
        return new GameSettings(path, UiTheme.CYBER);
    }

    public Path filePath() {
        return filePath;
    }

    public UiTheme theme() {
        return theme;
    }

    public void setTheme(UiTheme theme) {
        var next = theme == null ? UiTheme.CYBER : theme;
        if (this.theme == next) return;
        this.theme = next;
        save();
    }

    public void apply() {
        theme.apply();
    }

    public void resetToDefaults() {
        setTheme(UiTheme.CYBER);
    }

    public void save() {
        try {
            var target = filePath.toAbsolutePath();
            var parent = target.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            var temp = Files.createTempFile(parent != null ? parent : Path.of("."), ".settings-", ".tmp");
            try {
                MAPPER.writerWithDefaultPrettyPrinter().writeValue(temp.toFile(), new SettingsFile(theme.id()));
                try {
                    Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException ex) {
                    Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temp);
            }
        } catch (IOException ex) {
            log.error("Failed to save settings to {}", filePath, ex);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static final class SettingsFile {
        public String theme;

        @SuppressWarnings("unused")
        SettingsFile() {}

        SettingsFile(String theme) {
            this.theme = theme;
        }
    }
}
