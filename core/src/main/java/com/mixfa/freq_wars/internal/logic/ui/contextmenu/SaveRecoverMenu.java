package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.internal.logic.ui.UiUtils;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSystem;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImInt;
import imgui.type.ImString;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class SaveRecoverMenu implements RenderableMenu {
    private static final String PATH = "saves";
    private final boolean save;
    private final ImString saveFile = new ImString(128);
    private final SerializationSystem serializationSystem;

    private final Runnable onSaveRecover;
    private final ImInt selectedSave = new ImInt(0);
    private String[] saveFiles = new String[0];

    public SaveRecoverMenu(boolean save, SerializationSystem serializationSystem) {
        this(save, serializationSystem, () -> {});
    }

    public SaveRecoverMenu(boolean save, SerializationSystem serializationSystem, Runnable onSaveRecover) {
        this.save = save;
        this.serializationSystem = serializationSystem;
        this.onSaveRecover = onSaveRecover;

        Path saveDir = Path.of(PATH);

        try {
            // 1. Create the directory if it doesn't exist yet
            if (!Files.exists(saveDir)) {
                Files.createDirectories(saveDir);
            }

            // 2. Map only the file names for cleaner UI, instead of full relative paths
            if (!save) {
                try (Stream<Path> stream = Files.walk(saveDir, 1)) {
                    this.saveFiles = stream
                            .filter(Files::isRegularFile)
                            .map(path -> path.getFileName().toString())
                            .sorted()
                            .toArray(String[]::new);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    static boolean isValidName(String name) {
        return !name.isBlank() && !name.equals(".") && !name.equals("..")
                && !name.contains("/") && !name.contains("\\") && !name.contains(":");
    }

    private boolean renderSaveMenu() {
        boolean closeMenu = EscapeKeyInput.consumePress();
        if (closeMenu) return true;
        UiUtils.setNextWindowPosCenter();

        ImGui.begin("Save game", ImGuiWindowFlags.AlwaysAutoResize);
        try {
            ImGui.inputText("Savefile name", saveFile);

            String name = saveFile.get().trim();
            boolean valid = isValidName(name);
            if (!valid && !name.isEmpty()) ImGui.textDisabled("Enter a file name without folders.");
            ImGui.beginDisabled(!valid);
            boolean clicked = ImGui.button("Save!");
            ImGui.endDisabled();
            if (clicked && valid && serializationSystem.saveGameTo(Path.of(PATH, name).toString())) {
                onSaveRecover.run();
                closeMenu = true;
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        } finally {
            ImGui.end();
        }

        return closeMenu;
    }

    private boolean renderLoadMenu() {
        boolean closeMenu = EscapeKeyInput.consumePress();
        if (closeMenu) return true;
        UiUtils.setNextWindowPosCenter();

        ImGui.begin("Load game", ImGuiWindowFlags.AlwaysAutoResize);
        try {
            if (saveFiles.length == 0) {
                ImGui.textDisabled("No save files found.");
            } else {
                ImGui.combo("Choose savefile", selectedSave, saveFiles);

                if (ImGui.button("Load!")) {
                    int selectedIdx = selectedSave.get();
                    if (selectedIdx >= 0 && selectedIdx < saveFiles.length) {
                        // Resolve back to the absolute path using the filename
                        String fullPath = Path.of(PATH, saveFiles[selectedIdx]).toAbsolutePath().toString();
                        if (serializationSystem.recover(fullPath)) {
                            onSaveRecover.run();
                            closeMenu = true;
                        }
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            ImGui.end();
        }

        return closeMenu;
    }

    @Override
    public boolean render() {
        return save ? renderSaveMenu() : renderLoadMenu();
    }
}
