package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.mixfa.freq_wars.internal.logic.component.TextureComponent;
import com.mixfa.freq_wars.internal.logic.component.TransformComponent;
import com.mixfa.freq_wars.internal.utils.GameConstants;


public class EntityRenderingSystem extends IteratingSystem {
    private final SpriteBatch batch;
    private final OrthographicCamera camera;

    public EntityRenderingSystem(OrthographicCamera orthographicCamera, SpriteBatch batch) {
        // Выбираем все сущности, у которых есть позиция и тип тайла
        super(Family.all(TextureComponent.class, TransformComponent.class).get(), 1);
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
        var transform = TransformComponent.mapper.get(entity);

        batch.draw(textureComponent.region, transform.x * GameConstants.TILE_WIDTH, transform.y * GameConstants.TILE_HEIGHT, transform.width, transform.height);
    }
}
