package com.mixfa.freq_wars.internal.ui;

import com.mixfa.freq_wars.internal.GameEngineWrapper;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSystem;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;
import com.mixfa.freq_wars.internal.logic.ui.UiUtils;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.SaveRecoverMenu;
import imgui.ImGui;
import imgui.ImVec2;
import imgui.flag.ImGuiWindowFlags;

public class PauseGameScreen implements GameScreen {
    private final GameEngineWrapper gameEngineWrapper;
    private SaveRecoverMenu saveRecoverMenu;
    private static final ImVec2 buttonSize = new ImVec2(220, 44);

    public PauseGameScreen(GameEngineWrapper gameEngineWrapper) {
        this.gameEngineWrapper = gameEngineWrapper;
    }

    private void openSaveMenu(SaveRecoverMenu menu) {
        if (saveRecoverMenu != null) saveRecoverMenu.close();
        saveRecoverMenu = menu;
    }

    @Override
    public void render(float deltaTime) {
        UiUtils.setNextWindowPosCenter();
        ImGui.begin("Paused", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoCollapse);
        if (ImGui.button("Resume [Esc]", buttonSize))
            gameEngineWrapper.pauseState().closeMenu();
        if (ImGui.button("Save game", buttonSize))
            openSaveMenu(new SaveRecoverMenu(true, gameEngineWrapper.engine().getSystem(SerializationSystem.class)));
        if (ImGui.button("Load save", buttonSize))
            openSaveMenu(new SaveRecoverMenu(false, gameEngineWrapper.engine().getSystem(SerializationSystem.class), () -> {
                gameEngineWrapper.resetClock();
                gameEngineWrapper.pauseState().closeMenu();
            }));
        if (ImGui.button("Create new game", buttonSize))
            ImGui.openPopup("Confirm new game");
        if (ImGui.button("Exit", buttonSize))
            gameEngineWrapper.exit();

        if (ImGui.beginPopupModal("Confirm new game", ImGuiWindowFlags.AlwaysAutoResize)) {
            ImGui.textWrapped("Start a new world? Any unsaved progress in the current session will be lost.");
            if (ImGui.button("Start new game")) {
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

        if (saveRecoverMenu != null && saveRecoverMenu.render()) {
            saveRecoverMenu.close();
            saveRecoverMenu = null;
        }
    }

    @Override
    public void dispose() {
        if (saveRecoverMenu != null) {
            saveRecoverMenu.close();
            saveRecoverMenu = null;
        }
    }
}
