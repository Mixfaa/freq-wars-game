package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.internal.logic.ui.UiUtils;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSystem;
import imgui.ImGui;
import imgui.flag.ImGuiKey;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;
import imgui.type.ImInt;
import imgui.type.ImString;
import lombok.extern.slf4j.Slf4j;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Stream;

@Slf4j
public class SaveRecoverMenu implements RenderableMenu {
    private static final String PATH = "saves";
    private final boolean save;
    private final ImString saveFile = new ImString(128);
    private final SerializationSystem serializationSystem;

    private final Runnable onSaveRecover;
    private final ImInt selectedSave = new ImInt(0);
    private final ImBoolean windowOpen = new ImBoolean(true);
    private String[] saveFiles = new String[0];

    public SaveRecoverMenu(boolean save, SerializationSystem serializationSystem) {
        this(save, serializationSystem, () -> {});
    }

    public SaveRecoverMenu(boolean save, SerializationSystem serializationSystem, Runnable onSaveRecover) {
        this.save = save;
        this.serializationSystem = serializationSystem;
        this.onSaveRecover = onSaveRecover;

        refreshSaveFiles();
    }

    private void refreshSaveFiles() {
        Path saveDir = Path.of(PATH);
        try {
            if (!Files.exists(saveDir)) {
                Files.createDirectories(saveDir);
            }
            try (Stream<Path> stream = Files.walk(saveDir, 1)) {
                this.saveFiles = stream
                        .filter(Files::isRegularFile)
                        .map(path -> path.getFileName().toString())
                        .sorted()
                        .toArray(String[]::new);
            }
            if (selectedSave.get() >= saveFiles.length) selectedSave.set(Math.max(0, saveFiles.length - 1));
        } catch (Exception ex) {
            log.error("Failed to list save files in {}", saveDir, ex);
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

        windowOpen.set(true);
        ImGui.begin("Save game", windowOpen, ImGuiWindowFlags.AlwaysAutoResize);
        try {
            ImGui.inputTextWithHint("Savefile name", "e.g. foundry-1", saveFile);
            boolean submitKey = ImGui.isItemDeactivated()
                    && (ImGui.isKeyPressed(ImGuiKey.Enter, false) || ImGui.isKeyPressed(ImGuiKey.KeypadEnter, false));

            String name = saveFile.get().trim();
            boolean valid = isValidName(name);
            boolean exists = valid && Arrays.asList(saveFiles).contains(name);
            if (!valid && !name.isEmpty()) ImGui.textDisabled("Enter a file name without folders.");
            else if (exists) ImGui.textColored(255, 192, 90, 255, "Existing save will be overwritten.");

            if (saveFiles.length > 0) {
                ImGui.separatorText("Existing saves");
                ImGui.beginChild("ExistingSaves", 260.f, Math.min(120, saveFiles.length * 24 + 8));
                for (String existing : saveFiles) {
                    if (ImGui.selectable(existing, existing.equals(name))) saveFile.set(existing);
                }
                ImGui.endChild();
            }

            ImGui.beginDisabled(!valid);
            boolean clicked = ImGui.button(exists ? "Overwrite" : "Save!") || (valid && submitKey);
            ImGui.endDisabled();
            ImGui.sameLine();
            if (ImGui.button("Cancel")) closeMenu = true;
            if (clicked && valid && serializationSystem.saveGameTo(Path.of(PATH, name).toString())) {
                onSaveRecover.run();
                closeMenu = true;
            }
        } catch (Exception exception) {
            log.error("Error rendering save menu", exception);
        } finally {
            ImGui.end();
        }

        return closeMenu || !windowOpen.get();
    }

    private boolean renderLoadMenu() {
        boolean closeMenu = EscapeKeyInput.consumePress();
        if (closeMenu) return true;
        UiUtils.setNextWindowPosCenter();

        windowOpen.set(true);
        ImGui.begin("Load game", windowOpen, ImGuiWindowFlags.AlwaysAutoResize);
        try {
            if (saveFiles.length == 0) {
                ImGui.textDisabled("No save files found.");
                if (ImGui.button("Close")) closeMenu = true;
            } else {
                ImGui.combo("Choose savefile", selectedSave, saveFiles);

                if (ImGui.button("Load!")) {
                    int selectedIdx = selectedSave.get();
                    if (selectedIdx >= 0 && selectedIdx < saveFiles.length) {
                        String fullPath = Path.of(PATH, saveFiles[selectedIdx]).toAbsolutePath().toString();
                        if (serializationSystem.recover(fullPath)) {
                            onSaveRecover.run();
                            closeMenu = true;
                        }
                    }
                }
                ImGui.sameLine();
                if (ImGui.button("Delete")) ImGui.openPopup("Delete save");
                ImGui.sameLine();
                if (ImGui.button("Cancel")) closeMenu = true;

                if (ImGui.beginPopupModal("Delete save", ImGuiWindowFlags.AlwaysAutoResize)) {
                    int selectedIdx = selectedSave.get();
                    String targetName = selectedIdx >= 0 && selectedIdx < saveFiles.length ? saveFiles[selectedIdx] : "";
                    ImGui.textWrapped("Delete save file '" + targetName + "'?");
                    if (ImGui.button("Confirm delete")) {
                        try {
                            Files.deleteIfExists(Path.of(PATH, targetName));
                            refreshSaveFiles();
                        } catch (Exception ex) {
                            log.error("Failed to delete save {}", targetName, ex);
                        }
                        ImGui.closeCurrentPopup();
                    }
                    ImGui.sameLine();
                    if (ImGui.button("Cancel") || EscapeKeyInput.consumePress()) ImGui.closeCurrentPopup();
                    ImGui.endPopup();
                }
            }
        } catch (Exception ex) {
            log.error("Error rendering load menu", ex);
        } finally {
            ImGui.end();
        }

        return closeMenu || !windowOpen.get();
    }

    @Override
    public boolean render() {
        return save ? renderSaveMenu() : renderLoadMenu();
    }
}
