package com.mixfa.freq_wars.internal.ui;

import com.mixfa.freq_wars.internal.GameEngineWrapper;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSystem;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;
import com.mixfa.freq_wars.internal.logic.ui.UiUtils;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.SaveRecoverMenu;
import com.mixfa.freq_wars.internal.settings.GameSettings;
import imgui.ImGui;
import imgui.ImVec2;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;

public class PauseGameScreen implements GameScreen {
    private final GameEngineWrapper gameEngineWrapper;
    private final GameSettings gameSettings;
    private final ImBoolean windowOpen = new ImBoolean(true);
    private SaveRecoverMenu saveRecoverMenu;
    private GameSettingsMenu settingsMenu;
    private static final ImVec2 buttonSize = new ImVec2(220, 44);

    public PauseGameScreen(GameEngineWrapper gameEngineWrapper, GameSettings gameSettings) {
        this.gameEngineWrapper = gameEngineWrapper;
        this.gameSettings = gameSettings;
    }

    public boolean hasOpenSubmenu() {
        return saveRecoverMenu != null || settingsMenu != null;
    }

    private void openSaveMenu(SaveRecoverMenu menu) {
        closeSubmenus();
        saveRecoverMenu = menu;
    }

    private void openSettingsMenu() {
        closeSubmenus();
        settingsMenu = new GameSettingsMenu(gameSettings);
    }

    private void closeSubmenus() {
        if (saveRecoverMenu != null) {
            saveRecoverMenu.close();
            saveRecoverMenu = null;
        }
        if (settingsMenu != null) {
            settingsMenu.close();
            settingsMenu = null;
        }
    }

    @Override
    public void render(float deltaTime) {
        UiUtils.setNextWindowPosCenter();
        windowOpen.set(true);
        ImGui.begin("Paused", windowOpen, ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoCollapse);
        if (ImGui.button("Resume [Esc]", buttonSize) || !windowOpen.get()) {
            closeSubmenus();
            gameEngineWrapper.pauseState().closeMenu();
        }
        if (ImGui.button("Save game", buttonSize))
            openSaveMenu(new SaveRecoverMenu(true, gameEngineWrapper.engine().getSystem(SerializationSystem.class)));
        if (ImGui.button("Load save", buttonSize))
            openSaveMenu(new SaveRecoverMenu(false, gameEngineWrapper.engine().getSystem(SerializationSystem.class), () -> {
                gameEngineWrapper.resetClock();
                gameEngineWrapper.pauseState().closeMenu();
            }));
        if (ImGui.button("Settings", buttonSize))
            openSettingsMenu();
        if (ImGui.button("Create new game", buttonSize))
            ImGui.openPopup("Confirm new game");
        if (ImGui.button("Exit", buttonSize))
            gameEngineWrapper.exit();

        if (ImGui.beginPopupModal("Confirm new game", ImGuiWindowFlags.AlwaysAutoResize)) {
            ImGui.textWrapped("Start a new world? Any unsaved progress in the current session will be lost.");
            if (ImGui.button("Start new game")) {
                closeSubmenus();
                gameEngineWrapper.createNewGame();
                gameEngineWrapper.pauseState().closeMenu();
                ImGui.closeCurrentPopup();
            }
            ImGui.sameLine();
            if (ImGui.button("Cancel") || EscapeKeyInput.consumePress())
                ImGui.closeCurrentPopup();
            ImGui.endPopup();
        }

        ImGui.end();

        var saveMenu = saveRecoverMenu;
        if (saveMenu != null && saveMenu.render() && saveRecoverMenu == saveMenu) {
            saveMenu.close();
            saveRecoverMenu = null;
        }
        var settings = settingsMenu;
        if (settings != null && settings.render() && settingsMenu == settings) {
            settings.close();
            settingsMenu = null;
        }
    }

    @Override
    public void dispose() {
        closeSubmenus();
    }
}
