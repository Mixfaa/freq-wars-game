package com.mixfa.freq_wars.internal.logic.rendering;


import com.mixfa.freq_wars.internal.logic.industry.PowerSystem;
import com.mixfa.freq_wars.internal.logic.industry.BatteryComponent;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.mixfa.freq_wars.internal.logic.animation.AnimationSystem;
import com.mixfa.freq_wars.internal.logic.animation.AnimationSystem.SwordSwingComponent;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.player.component.PlayerComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;
import com.mixfa.freq_wars.internal.logic.enemy.component.EnemyComponent;
import java.util.EnumMap;
import com.mixfa.freq_wars.api.enumeration.StructureType;

public class EntityRenderingSystem {
    private final ImmutableArray<Entity> entities;
    private final ImmutableArray<Entity> nodes;
    private final SpriteBatch batch;
    private final OrthographicCamera camera;

    private final PowerSystem power;
    private final AtlasManagerSystem atlas;
    private final EnumMap<StructureType, TextureRegion> sprites = new EnumMap<>(StructureType.class);
    private final TextureRegion pixel;
    private final TextureRegion[] drills = new TextureRegion[AnimationSystem.DRILL_FRAMES];

    public EntityRenderingSystem(Engine engine, OrthographicCamera orthographicCamera, SpriteBatch batch) {
        entities = engine.getEntitiesFor(Family.all(PositionComponent.class)
                .one(StructureComponent.class, EnemyComponent.class, PlayerComponent.class).get());
        nodes = engine.getEntitiesFor(Family.all(StructureComponent.class, PositionComponent.class).get());
        atlas = engine.getSystem(AtlasManagerSystem.class);
        for (var type : StructureType.values()) sprites.put(type, atlas.findRegion(StructureDefinition.of(type).sprite));
        power = engine.getSystem(PowerSystem.class);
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
            drawLinks();
            // Mobile units always pass over structures, regardless of spawn order.
            drawLayer(PositionType.STATIC);
            drawLayer(PositionType.DYNAMIC);
        } finally {
            batch.setColor(1, 1, 1, 1);
            batch.end();
        }
    }

    private void drawLinks() {
        float halfWidth = camera.viewportWidth * camera.zoom / 2 + 5;
        float halfHeight = camera.viewportHeight * camera.zoom / 2 + 5;
        for (var node : nodes) {
            var source = StructureComponent.mapper.get(node).structControl;
            var a = PositionComponent.mapper.get(node);
            float x = a.x + (a.width - GameConstants.TILE_WIDTH) / 2;
            float y = a.y + (a.height - GameConstants.TILE_HEIGHT) / 2;
            for (int i = 0; i < source.ports().size(); i++) {
                var target = source.ports().get(i);
                if (source.id() >= target.id()) continue;
                var b = PositionComponent.mapper.get(target.entity);
                if (b == null) continue;
                if (areNeighbors(a, b)) continue;
                float endX = b.x + (b.width - GameConstants.TILE_WIDTH) / 2;
                float endY = b.y + (b.height - GameConstants.TILE_HEIGHT) / 2;
                if (Math.min(x, endX) > camera.position.x + halfWidth ||
                        Math.max(x, endX) < camera.position.x - halfWidth ||
                        Math.min(y, endY) > camera.position.y + halfHeight ||
                        Math.max(y, endY) < camera.position.y - halfHeight) continue;
                float dx = endX - x, dy = endY - y;
                float length = (float) Math.sqrt(dx * dx + dy * dy);
                float angle = MathUtils.atan2Deg(dy, dx);
                batch.setColor(.04f, .06f, .1f, 1);
                batch.draw(pixel, x, y - 3, 0, 3, length, 6, 1, 1, angle);
                batch.setColor(.32f, .85f, .84f, .85f);
                batch.draw(pixel, x, y - 1, 0, 1, length, 2, 1, 1, angle);
            }
        }
        batch.setColor(1, 1, 1, 1);
    }

    private static boolean areNeighbors(PositionComponent first, PositionComponent second) {
        return first.x <= second.x + second.width && second.x <= first.x + first.width
                && first.y <= second.y + second.height && second.y <= first.y + first.height;
    }

    private void drawElectricalStatus(Entity entity, float x, float y) {
        var structure = StructureComponent.mapper.get(entity);
        if (structure == null) return;
        var unit = ControlUnitComponent.mapper.get(entity);
        if (unit != null && unit.powerLost) {
            batch.setColor(.12f, .07f, .06f, .96f);
            batch.draw(pixel, x + 18, y + 18, 14, 15);
            batch.setColor(1, .55f, .12f, 1);
            batch.draw(pixel, x + 25, y + 26, 4, 5);
            batch.draw(pixel, x + 22, y + 24, 7, 3);
            batch.draw(pixel, x + 22, y + 20, 3, 5);
        } else switch (structure.type) {
            case SOLAR_ARRAY -> {
                batch.setColor(.68f, .85f, 1, 1);
                batch.draw(pixel, x + 2, y + 7, 28, 20);
                batch.setColor(.07f, .12f, .24f, 1);
                batch.draw(pixel, x + 3, y + 8, 26, 18);
                for (int i = 0; i < 4; i++) {
                    for (int j = 0; j < 3; j++) {
                        if (power.day()) batch.setColor(.14f, .39f + j * .08f, .83f, 1);
                        else batch.setColor(.13f, .2f, .35f, 1);
                        batch.draw(pixel, x + 4 + i * 6, y + 9 + j * 6, 5, 5);
                    }
                }
            }
            case BATTERY -> {
                var battery = entity.getComponent(BatteryComponent.class);
                batch.setColor(.05f, .12f, .14f, 1);
                batch.draw(pixel, x + 7, y + 5, 18, 20);
                batch.setColor(.41f, .96f, .63f, 1);
                batch.draw(pixel, x + 12, y + 25, 8, 3);
                for (int i = 0; i < 4; i++) {
                    if (battery.charge * 4 <= i * BatteryComponent.CAPACITY) batch.setColor(.16f, .29f, .3f, 1);
                    batch.draw(pixel, x + 9, y + 7 + 4 * i, 14, 3);
                }
            }
            case FUSION_REACTOR -> {
                batch.setColor(.24f, .97f, 1, 1);
                for (int i = 0; i < 8; i++) {
                    float angle = i * 45 + (power.time() % 360);
                    batch.draw(pixel, x + 14 + MathUtils.cosDeg(angle) * 10,
                            y + 14 + MathUtils.sinDeg(angle) * 10, 4, 4);
                }
                batch.draw(pixel, x + 12, y + 12, 8, 8);
                batch.setColor(1, 1, 1, 1);
                batch.draw(pixel, x + 14, y + 14, 4, 4);
            }
            default -> { return; }
        }
        batch.setColor(1, 1, 1, 1);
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

            var structure = StructureComponent.mapper.get(entity);
            var enemy = EnemyComponent.mapper.get(entity);
            var region = structure != null ? sprites.get(structure.type)
                    : atlas.region(enemy == null ? AtlasManagerSystem.Texture.PLAYER : AtlasManagerSystem.Texture.valueOf(enemy.enemyType.name()));
            var hp = HealthComponent.mapper.get(entity);
            int drillFrame = AnimationSystem.drillFrame(entity);
            if (drillFrame >= 0) region = drills[drillFrame];

            batch.setColor(0.02f, 0.03f, 0.08f, 0.48f);
            batch.draw(region, x + 3, y - 4, pos.width, pos.height);
            batch.setColor(1, 1, 1, 1);
            batch.draw(region, x, y, pos.width, pos.height);
            if (layer == PositionType.STATIC) drawElectricalStatus(entity, x, y);
            var player = PlayerComponent.mapper.get(entity);
            if (player != null) {
                var swing = SwordSwingComponent.mapper.get(entity);
                if (swing != null) {
                    batch.draw(atlas.region(AtlasManagerSystem.Texture.SWORD),
                            pos.x + swing.gripX() - 4, pos.y + swing.gripY() - 16,
                            4, 16, 32, 32, 1, 1, swing.angle());
                }
                batch.setColor(.05f, .06f, .1f, 1);
                batch.draw(pixel, x, y + pos.height, pos.width, 4);
                batch.setColor(.32f, .85f, .84f, 1);
                batch.draw(pixel, x + 1, y + pos.height + 1, (pos.width - 2) * player.energy / 100, 2);
                batch.setColor(1, 1, 1, 1);
            }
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
