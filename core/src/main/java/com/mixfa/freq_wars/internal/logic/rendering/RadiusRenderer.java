package com.mixfa.freq_wars.internal.logic.rendering;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealingComponent;
import com.mixfa.freq_wars.internal.logic.jammer.component.JammerComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.radar.component.RadarComponent;
import com.mixfa.freq_wars.internal.logic.wire.component.TransmitterComponent;

public class RadiusRenderer {
    private final ImmutableArray<Entity> entities;
    private final OrthographicCamera camera;
    private final ShapeRenderer shapeRenderer;

    public RadiusRenderer(Engine engine, OrthographicCamera camera, ShapeRenderer shapeRenderer) {
        entities = engine.getEntitiesFor(Family.all(PositionComponent.class)
                .one(RadarComponent.class, DamageComponent.class, HealingComponent.class, TransmitterComponent.class)
                .get());
        this.camera = camera;
        this.shapeRenderer = shapeRenderer;
    }

    public void render(int x, int y, boolean all) {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        try {
            for (Entity entity : entities) {
                var pos = PositionComponent.mapper.get(entity);
                if (all || (pos.tilePosX() == x && pos.tilePosY() == y)) renderEntity(entity);
            }
        } finally {
            shapeRenderer.end();
        }
    }

    private void renderEntity(Entity entity) {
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
            shapeRenderer.setColor(Color.SKY);
            shapeRenderer.circle(pos.x, pos.y, TransmitterComponent.RADIUS_TILES * GameConstants.TILE_HEIGHT);
        } else if (radar != null) {
            shapeRenderer.setColor(Color.CYAN);
            shapeRenderer.circle(pos.x, pos.y, RadarComponent.RADAR_RADIUS);
        }

        // jammer facing arc
        if (jammer != null && damage != null) {
            shapeRenderer.setColor(Color.YELLOW);
            shapeRenderer.arc(pos.x, pos.y, damage.maxRadius, jammer.angle, JammerComponent.DAMAGE_ANGLE);
        }
    }
}