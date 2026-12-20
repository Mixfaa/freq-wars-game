package com.mixfa.freq_wars.internal.logic.rendering;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.component.TextureComponent;

public class EntityRenderingSystem {
    private final ImmutableArray<Entity> entities;
    private final SpriteBatch batch;
    private final OrthographicCamera camera;

    private final TextureRegion pixel;
    private final TextureRegion[] drills = new TextureRegion[4];

    public EntityRenderingSystem(Engine engine, OrthographicCamera orthographicCamera, SpriteBatch batch) {
        entities = engine.getEntitiesFor(Family.all(TextureComponent.class, PositionComponent.class).get());
        var atlas = engine.getSystem(AtlasManagerSystem.class);
        pixel = atlas.findRegion("pixel");
        drills[0] = atlas.findRegion("drill");
        for (int i = 1; i < drills.length; i++) drills[i] = atlas.findRegion("drill" + i);
        this.batch = batch;
        this.camera = orthographicCamera;
    }

    public void render() {
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        try {
            // Mobile units always pass over structures, regardless of spawn order.
            drawLayer(PositionType.STATIC);
            drawLayer(PositionType.DYNAMIC);
        } finally {
            batch.setColor(1, 1, 1, 1);
            batch.end();
        }
    }

    private void drawLayer(PositionType layer) {
        float halfWidth = camera.viewportWidth * camera.zoom / 2;
        float halfHeight = camera.viewportHeight * camera.zoom / 2;
        for (Entity entity : entities) {
            var pos = PositionComponent.mapper.get(entity);
            if (pos.positionType != layer) continue;
            float x = pos.x - GameConstants.TILE_WIDTH_HALF;
            float y = pos.y - GameConstants.TILE_HEIGHT_HALF;
            if (x > camera.position.x + halfWidth || x + pos.width + 3 < camera.position.x - halfWidth
                    || y - 4 > camera.position.y + halfHeight || y + pos.height < camera.position.y - halfHeight)
                continue;

            var region = TextureComponent.mapper.get(entity).region;
            var hp = HealthComponent.mapper.get(entity);
            var miner = MinerComponent.mapper.get(entity);
            if (miner != null && (hp == null || hp.isWorking()))
                region = drills[(miner.timer.ticks() / 5) % drills.length];

            batch.setColor(0.02f, 0.03f, 0.08f, 0.48f);
            batch.draw(region, x + 3, y - 4, pos.width, pos.height);
            batch.setColor(1, 1, 1, 1);
            batch.draw(region, x, y, pos.width, pos.height);
            if (hp != null && hp.health < hp.maxHealth) {
                batch.setColor(0.05f, 0.06f, 0.1f, 1);
                batch.draw(pixel, x + 1, y, pos.width - 2, 5);
                if (hp.isWorking()) batch.setColor(1, 0.72f, 0.22f, 1);
                else batch.setColor(1, 0.22f, 0.25f, 1);
                batch.draw(pixel, x + 2, y + 1, (pos.width - 4) * hp.health / hp.maxHealth, 3);
                batch.setColor(1, 1, 1, 1);
            }
        }
    }
}
