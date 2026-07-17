package com.mixfa.freq_wars.internal.logic.rendering;


import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.mixfa.freq_wars.internal.logic.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.radius.RadiusComponent;
import com.mixfa.freq_wars.internal.logic.rendering.component.TextureComponent;


public class EntityRenderingSystem extends IteratingSystem {
    private final SpriteBatch batch;
    private final OrthographicCamera camera;

    public EntityRenderingSystem(OrthographicCamera orthographicCamera, SpriteBatch batch) {
        super(Family.all(TextureComponent.class, PositionComponent.class).get(), 1);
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

    private final Color color = new Color(0, 0, 0, 1);

    private void setColorForHealth(float maxHealth, float health) {
        var pct = health / maxHealth;
        color.r = 1.f - pct; // Чем меньше здоровья, тем больше красного (от 0.0 до 1.0)
        color.g = pct;       // Чем меньше здоровья, тем меньше зелёного (от 1.0 до 0.0)
        color.b = 0.f;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var textureComponent = TextureComponent.mapper.get(entity);
        var transform = PositionComponent.mapper.get(entity);

        var healthCmp = HealthComponent.mapper.get(entity);
        var prevColor = batch.getColor();
        float prevR = prevColor.r;
        float prevG = prevColor.g;
        float prevB = prevColor.b;
        float prevA = prevColor.a;
        if (healthCmp != null)
        {
            setColorForHealth(healthCmp.maxHealth, healthCmp.health);
            batch.setColor(color);
        }
        batch.draw(textureComponent.region, transform.x - GameConstants.TILE_WIDTH_HALF, transform.y - GameConstants.TILE_HEIGHT_HALF, GameConstants.TILE_WIDTH, GameConstants.TILE_HEIGHT);
        batch.setColor(
                prevR,
                prevG,
                prevB,
                prevA
        );
    }
}
