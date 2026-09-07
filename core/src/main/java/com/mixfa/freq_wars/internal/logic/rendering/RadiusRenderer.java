package com.mixfa.freq_wars.internal.logic.rendering;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.mixfa.freq_wars.api.model.GameConstants;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealingComponent;
import com.mixfa.freq_wars.internal.logic.jammer.component.JammerComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.radar.component.RadarComponent;
import com.mixfa.freq_wars.internal.logic.wire.component.TransmitterComponent;

public class RadiusRenderer extends IteratingSystem {
    private final OrthographicCamera camera;
    private final ShapeRenderer shapeRenderer;

    public RadiusRenderer(OrthographicCamera camera, ShapeRenderer shapeRenderer) {
        super(Family.all(PositionComponent.class).one(RadarComponent.class, DamageComponent.class, HealingComponent.class, TransmitterComponent.class).get(), 2);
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
        var transmitter = TransmitterComponent.mapper.get(entity);
        var radar = RadarComponent.mapper.get(entity);
        var jammer = JammerComponent.mapper.get(entity);
        if (damage != null) {
            shapeRenderer.setColor(Color.RED);
            shapeRenderer.circle(pos.x, pos.y, damage.maxRadius);
        } else if (healing != null) {
            shapeRenderer.setColor(Color.GREEN);
            shapeRenderer.circle(pos.x, pos.y, healing.radius);
        } else if (transmitter != null) {
            shapeRenderer.setColor(Color.BROWN);
            shapeRenderer.circle(pos.x, pos.y, TransmitterComponent.RADIUS_TILES * GameConstants.TILE_HEIGHT);
        } else if (radar != null) {
            shapeRenderer.setColor(Color.FOREST);
            shapeRenderer.circle(pos.x, pos.y, RadarComponent.RADAR_RADIUS);
        }

        // jammer facing arc
        if (jammer != null && damage != null) {
            shapeRenderer.setColor(Color.YELLOW);
            shapeRenderer.arc(pos.x, pos.y, damage.maxRadius, jammer.angle, JammerComponent.DAMAGE_ANGLE);
        }
    }
}