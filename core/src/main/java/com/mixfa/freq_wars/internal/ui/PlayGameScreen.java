package com.mixfa.freq_wars.internal.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.internal.GameEngineWrapper;
import com.mixfa.freq_wars.internal.logic.ui.UIRenderingSystem;
import lombok.RequiredArgsConstructor;


public class PlayGameScreen implements GameScreen {
    private final GameEngineWrapper gameEngineWrapper;
    private final PauseGameScreen pauseScreen ;

    private final LazyConstant<UIRenderingSystem> uiRenderingSystem = LazyConstant.of(this::loadUIRenderingSystem);

    public PlayGameScreen(GameEngineWrapper gameEngineWrapper) {
        this.gameEngineWrapper = gameEngineWrapper;
        this.pauseScreen = new PauseGameScreen(gameEngineWrapper);
    }

    private UIRenderingSystem loadUIRenderingSystem() {
        return gameEngineWrapper.engine().getSystem(UIRenderingSystem.class);
    }

    @Override
    public void render(float deltaTime) {
        var controlProcessingPaused =  uiRenderingSystem.get().isControlProcessingPaused();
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