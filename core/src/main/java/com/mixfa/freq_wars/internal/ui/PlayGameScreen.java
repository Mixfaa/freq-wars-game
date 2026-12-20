package com.mixfa.freq_wars.internal.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.internal.GameEngineWrapper;


public class PlayGameScreen implements GameScreen {
    private final GameEngineWrapper gameEngineWrapper;
    private final PauseGameScreen pauseScreen;

    public PlayGameScreen(GameEngineWrapper gameEngineWrapper) {
        this.gameEngineWrapper = gameEngineWrapper;
        this.pauseScreen = new PauseGameScreen(gameEngineWrapper);
    }

    @Override
    public void render(float deltaTime) {
        var controlProcessingPaused = gameEngineWrapper.isControlProcessingPaused();
        gameEngineWrapper.update(deltaTime);

        if (gameEngineWrapper.paused())
            pauseScreen.render(deltaTime);

        if (!controlProcessingPaused && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
            gameEngineWrapper.pause(!gameEngineWrapper.paused());
    }

    @Override
    public void dispose() {

    }
}