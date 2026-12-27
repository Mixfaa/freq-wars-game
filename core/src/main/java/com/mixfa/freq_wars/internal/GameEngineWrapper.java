package com.mixfa.freq_wars.internal;

import com.mixfa.freq_wars.internal.logic.core.Simulation;
import com.mixfa.freq_wars.internal.logic.industry.PowerSystem;
import com.badlogic.ashley.core.Engine;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeLoadingSystem;
import com.mixfa.freq_wars.internal.logic.control.CameraControl;
import com.mixfa.freq_wars.internal.logic.core.impl.WebSocketLoggerImpl;
import com.mixfa.freq_wars.internal.logic.ui.*;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;
import com.mixfa.freq_wars.internal.logic.player.MovementKeys;
import com.mixfa.freq_wars.internal.logic.player.PlayerSystem;
import com.mixfa.freq_wars.internal.logic.ui.window.SettingsWindowManager;
import imgui.ImGui;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.rendering.GameRenderer;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSystem;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.Random;

@Accessors(fluent = true)
public class GameEngineWrapper {
    private final Random random = new Random();
    @Getter
    private final OrthographicCamera camera = new OrthographicCamera();
    private final WebSocketLoggerImpl webSocketLogger = new WebSocketLoggerImpl();
    private final CodeExecutionSystem codeExecutionSystem = new CodeExecutionSystem(webSocketLogger);
    private final CodeLoadingSystem codeLoadingSystem = new CodeLoadingSystem(codeExecutionSystem);

    @Getter
    private final Engine engine = new Engine();

    @Getter
    private final NotificationDisplay notifications = new NotificationDisplay();
    @Getter
    private final ErrorDisplay errors = new ErrorDisplay();
    private Simulation simulation;
    private GameRenderer renderer;
    private GameLoop loop;
    private final MovementKeys movementKeys;
    private PlayerSystem player;
    @Getter
    private final PauseState pauseState = new PauseState();

    public GameEngineWrapper(MovementKeys movementKeys) {
        this.movementKeys = movementKeys;
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    public void createSystems() {
        engine.addSystem(new AtlasManagerSystem());
        simulation = new Simulation(engine, notifications, webSocketLogger);
        notifications.bind(simulation.events);
        player = engine.getSystem(PlayerSystem.class);
        var mapSystem = engine.getSystem(MapSystem.class);
        var serializationSystem = new SerializationSystem(simulation.entities, simulation.tokens, notifications,
            codeExecutionSystem, mapSystem, engine.getSystem(CloudStorageSystem.class));
        engine.addSystem(serializationSystem);
        var clipboard = new CopypasteBuffer(notifications);

        var uiServices = new UIServicesContainer.LazyImpl();
        var sc = new SystemsContainer(
            simulation.game, simulation.options, clipboard,
            codeExecutionSystem, engine.getSystem(StructureSystem.class), mapSystem, engine.getSystem(NetworkModel.class), serializationSystem,
            engine.getSystem(ResourceProcessingSystem.class), engine.getSystem(StructureUpdateSystem.class), camera, errors, notifications, uiServices);

        uiServices.dataEditMenuRenderer = new NetworkDataEditMenuRenderer(clipboard, sc);
        uiServices.settingsWindowManager = new SettingsWindowManager();

        var ui = new UIRenderingSystem(pauseState, sc);

        Gdx.input.setInputProcessor(new CameraControl(camera, ui));
        renderer = new GameRenderer(engine, camera, mapSystem, ui, simulation.events);
        loop = new GameLoop(engine, renderer::render, webSocketLogger::logException);

        codeExecutionSystem.initVariables();

        codeLoadingSystem.reloadProject();
        codeLoadingSystem.startWatching();
    }

    public void update(float deltaTime) {
        codeLoadingSystem.reloadIfRequired();

        try {
            boolean paused = pauseState.paused();
            player.sampleInput(movementKeys, !paused && !isControlProcessingPaused() && !ImGui.getIO().getWantCaptureKeyboard());
            if (paused) engine.getSystem(PowerSystem.class).calculate(false);
            loop.frame(deltaTime, paused);
        } catch (Exception e) {
            webSocketLogger.logException(e);
        }
    }

    public boolean isControlProcessingPaused() {
        return renderer.isControlProcessingPaused();
    }

    public void resetClock() {
        loop.reset();
    }

    public void createNewGame() {
        resetClock();
        simulation.reset(random.nextInt());
    }

    public void dispose() {
        codeLoadingSystem.dispose();
        codeExecutionSystem.dispose();
        notifications.unbind();
        if (simulation != null) simulation.close();
        renderer.dispose();
        engine.getSystem(AtlasManagerSystem.class).getAtlas().dispose();
    }

    public void exit() {
        System.exit(0);
    }
}
