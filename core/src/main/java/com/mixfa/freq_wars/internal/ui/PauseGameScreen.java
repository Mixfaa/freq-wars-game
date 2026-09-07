package com.mixfa.freq_wars.internal.ui;

import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PauseGameScreen implements GameScreen {

    @Override
    public void render(float deltaTime) {
        Utils.setNextWindowPosCenter();
        ImGui.begin("pause screen", ImGuiWindowFlags.AlwaysAutoResize);
        ImGui.button("Create new game");
        ImGui.end();
    }

    @Override
    public void dispose() {
    }
}