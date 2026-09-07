package com.mixfa.freq_wars.internal.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.internal.GameEngineWrapper;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PlayGameScreen implements GameScreen {
    private final GameEngineWrapper gameEngineWrapper;
    private final PauseGameScreen pauseScreen = new PauseGameScreen();

    @Override
    public void render(float deltaTime) {
        gameEngineWrapper.update(deltaTime);

        if (gameEngineWrapper.paused())
            pauseScreen.render(deltaTime);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
            gameEngineWrapper.pause(!gameEngineWrapper.paused());
    }

    @Override
    public void dispose() {

    }
}