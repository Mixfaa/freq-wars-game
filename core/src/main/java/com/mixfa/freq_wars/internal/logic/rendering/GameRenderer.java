package com.mixfa.freq_wars.internal.logic.rendering;

import com.badlogic.ashley.core.Engine;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.ui.UIRenderingSystem;

public final class GameRenderer implements Disposable {
    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final OrthographicCamera camera;
    private final MapRenderer map;
    private final EntityRenderingSystem sprites;
    private final FloatingCombatText combatText;
    private final RadiusRenderer radii;
    private final UIRenderingSystem ui;

    public GameRenderer(Engine engine, OrthographicCamera camera, MapSystem map, UIRenderingSystem ui,
                        GameEvents events) {
        this.camera = camera;
        this.ui = ui;
        this.map = new MapRenderer(map, camera, batch, engine.getSystem(AtlasManagerSystem.class));
        sprites = new EntityRenderingSystem(engine, camera, batch, events);
        combatText = new FloatingCombatText(events);
        radii = new RadiusRenderer(engine, camera, shapes);
    }

    public void render() {
        camera.update();
        map.render();
        sprites.render();
        combatText.render(batch, camera);
        radii.render(ui.selectionTileX(), ui.selectionTileY(), ui.showRanges());
        ui.render();
    }

    public boolean isControlProcessingPaused() {
        return ui.isControlProcessingPaused();
    }

    @Override
    public void dispose() {
        ui.dispose();
        sprites.dispose();
        combatText.dispose();
        batch.dispose();
        shapes.dispose();
    }
}
