package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.mixfa.freq_wars.internal.logic.component.TextureComponent;
import com.mixfa.freq_wars.internal.logic.component.TileComponent;
import com.mixfa.freq_wars.internal.utils.GameConstants;


public class TileRenderingSystem extends IteratingSystem {
    private final SpriteBatch batch;
    private final OrthographicCamera camera;

    public TileRenderingSystem(OrthographicCamera orthographicCamera, SpriteBatch batch) {
        super(Family.all(TextureComponent.class, TileComponent.class).get(), 1);
        this.batch = batch;
        this.camera = orthographicCamera;
    }

    @Override
    public void update(float deltaTime) {
        // Важно: обновляем матрицу камеры перед отрисовкой
        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        super.update(deltaTime); // Вызывает processEntity для каждой сущности
        batch.end();
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var textureComponent = TextureComponent.mapper.get(entity);
        var transform = TileComponent.mapper.get(entity);

        batch.draw(textureComponent.region, transform.x * GameConstants.TILE_WIDTH, transform.y * GameConstants.TILE_HEIGHT,
                GameConstants.TILE_WIDTH, GameConstants.TILE_HEIGHT);
    }
}
