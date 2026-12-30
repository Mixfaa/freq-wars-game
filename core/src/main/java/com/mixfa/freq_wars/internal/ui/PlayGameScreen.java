package com.mixfa.freq_wars.internal.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.internal.GameEngineWrapper;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;
import com.mixfa.freq_wars.internal.settings.GameSettings;
import imgui.ImGui;


public class PlayGameScreen implements GameScreen {
    private final GameEngineWrapper gameEngineWrapper;
    private final PauseGameScreen pauseScreen;

    public PlayGameScreen(GameEngineWrapper gameEngineWrapper, GameSettings gameSettings) {
        this.gameEngineWrapper = gameEngineWrapper;
        this.pauseScreen = new PauseGameScreen(gameEngineWrapper, gameSettings);
    }

    @Override
    public void render(float deltaTime) {
        var pause = gameEngineWrapper.pauseState();
        if (!gameEngineWrapper.isControlProcessingPaused()) {
            if (!(pause.menuOpen() && pauseScreen.hasOpenSubmenu()) && EscapeKeyInput.consumePress())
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
        pauseScreen.dispose();
    }
}
