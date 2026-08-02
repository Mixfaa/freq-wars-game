package com.mixfa.freq_wars.internal.logic.rendering;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealingComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;

public class RadiusRenderer extends IteratingSystem {
    private final OrthographicCamera camera;
    private final ShapeRenderer shapeRenderer;

    public RadiusRenderer(OrthographicCamera camera, ShapeRenderer shapeRenderer) {
        super(Family.all(PositionComponent.class).one(DamageComponent.class, HealingComponent.class).get(), 2);
        this.camera = camera;
        this.shapeRenderer = shapeRenderer;
    }

    @Override
    public void update(float deltaTime) {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        super.update(deltaTime);
        shapeRenderer.end();
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var pos = PositionComponent.mapper.get(entity);
        var damage = DamageComponent.mapper.get(entity);
        var healing = HealingComponent.mapper.get(entity);

        if (damage != null) {
            shapeRenderer.setColor(Color.RED);
            shapeRenderer.circle(pos.x, pos.y, damage.maxRadius);
        } else if (healing != null) {
            shapeRenderer.setColor(Color.GREEN);
            shapeRenderer.circle(pos.x, pos.y, healing.radius);
        }
    }
}