package com.mixfa.freq_wars.internal.ui;

import com.mixfa.freq_wars.internal.GameEngineWrapper;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PauseGameScreen implements GameScreen {
    private final GameEngineWrapper gameEngineWrapper;
    @Override
    public void render(float deltaTime) {
        Utils.setNextWindowPosCenter();
        ImGui.begin("pause screen", ImGuiWindowFlags.AlwaysAutoResize);
        if (ImGui.button("Create new game"))
            gameEngineWrapper.createNewGame();

        ImGui.end();
    }

    @Override
    public void dispose() {
    }
}