package com.mixfa.freq_wars.internal.ui;

import com.mixfa.freq_wars.internal.logic.ui.UiUtils;

import com.mixfa.freq_wars.internal.GameEngineWrapper;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSystem;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.SaveRecoverMenu;
import imgui.ImGui;
import imgui.ImVec2;
import imgui.flag.ImGuiWindowFlags;


public class PauseGameScreen implements GameScreen {
    private final GameEngineWrapper gameEngineWrapper;
    private SaveRecoverMenu saveRecoverMenu;
    private static final ImVec2 buttonSize = new ImVec2(200, 50);

    public PauseGameScreen(GameEngineWrapper gameEngineWrapper) {
        this.gameEngineWrapper = gameEngineWrapper;
    }

    @Override
    public void render(float deltaTime) {
        UiUtils.setNextWindowPosCenter();
        ImGui.begin("pause screen", ImGuiWindowFlags.AlwaysAutoResize);
        if (ImGui.button("Create new game", buttonSize))
            gameEngineWrapper.createNewGame();
        if (ImGui.button("Save game", buttonSize))
            saveRecoverMenu = new SaveRecoverMenu(true, gameEngineWrapper.engine().getSystem(SerializationSystem.class));
        if (ImGui.button("Load save", buttonSize))
            saveRecoverMenu = new SaveRecoverMenu(false, gameEngineWrapper.engine().getSystem(SerializationSystem.class),
                    gameEngineWrapper::resetClock);
        if (ImGui.button("Exit", buttonSize))
            gameEngineWrapper.exit();

        ImGui.end();

        if (saveRecoverMenu != null && saveRecoverMenu.render())
            saveRecoverMenu = null;
    }

    @Override
    public void dispose() {
    }
}
