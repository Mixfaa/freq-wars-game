package com.mixfa.freq_wars.internal.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.internal.GameEngineWrapper;
import imgui.ImGui;


public class PlayGameScreen implements GameScreen {
    private final GameEngineWrapper gameEngineWrapper;
    private final PauseGameScreen pauseScreen;

    public PlayGameScreen(GameEngineWrapper gameEngineWrapper) {
        this.gameEngineWrapper = gameEngineWrapper;
        this.pauseScreen = new PauseGameScreen(gameEngineWrapper);
    }

    @Override
    public void render(float deltaTime) {
        var pause = gameEngineWrapper.pauseState();
        if (!gameEngineWrapper.isControlProcessingPaused()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
                pause.toggleMenu();
            else if (!pause.menuOpen() && !ImGui.getIO().getWantCaptureKeyboard()
                    && Gdx.input.isKeyJustPressed(Input.Keys.P))
                pause.toggleFreeze();
        }

        gameEngineWrapper.update(deltaTime);
        if (pause.menuOpen())
            pauseScreen.render(deltaTime);
    }

    @Override
    public void dispose() {

    }
}