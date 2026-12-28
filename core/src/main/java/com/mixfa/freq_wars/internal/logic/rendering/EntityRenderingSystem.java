package com.mixfa.freq_wars.internal.logic.rendering;


import com.mixfa.freq_wars.internal.logic.industry.PowerSystem;
import com.mixfa.freq_wars.internal.logic.industry.BatteryComponent;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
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
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import com.mixfa.freq_wars.api.enumeration.StructureType;

public class EntityRenderingSystem implements Disposable {
    private static final float PACKET_PULSE_SECONDS = 0.8f;
    private static final Color OTHER_PACKET_COLOR = new Color(.96f, .96f, 1f, 1f);
    private static final Map<ResourceType, Color> RESOURCE_PACKET_COLORS = createResourcePacketColors();
    private final ImmutableArray<Entity> entities;
    private final ImmutableArray<Entity> nodes;
    private final SpriteBatch batch;
    private final OrthographicCamera camera;

    private final PowerSystem power;
    private final AtlasManagerSystem atlas;
    private final EnumMap<StructureType, TextureRegion> sprites = new EnumMap<>(StructureType.class);
    private final TextureRegion pixel;
    private final TextureRegion[] drills = new TextureRegion[AnimationSystem.DRILL_FRAMES];
    private final Map<DirectedLink, PacketPulse> packetPulses = new HashMap<>();
    private final GameEvents.Subscription packetTransferSubscription;
    private float animationTime;

    public EntityRenderingSystem(Engine engine, OrthographicCamera orthographicCamera, SpriteBatch batch,
                                 GameEvents events) {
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
        packetTransferSubscription = events.subscribe(GameEvent.PacketTransferred.class, this::onPacketTransferred);
    }

    public void render() {
        advancePacketPulses();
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
            var outputs = source.ports().outputs();
            for (int i = 0; i < outputs.size(); i++) {
                var target = outputs.get(i);
                boolean bidirectional = target.ports().canSendTo(source);
                if (bidirectional && source.id() >= target.id()) continue;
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
                if (length < 1e-3f) continue;
                float angle = MathUtils.atan2Deg(dy, dx);
                float ux = dx / length, uy = dy / length;
                if (bidirectional) {
                    // Bidirectional: dual parallel cyan rails + opposing chevrons
                    float nx = -uy * 1.5f, ny = ux * 1.5f;
                    batch.setColor(.04f, .06f, .1f, 1);
                    batch.draw(pixel, x, y - 4, 0, 4, length, 8, 1, 1, angle);
                    batch.setColor(.32f, .85f, .84f, .85f);
                    batch.draw(pixel, x + nx, y + ny - 0.75f, 0, 0.75f, length, 1.5f, 1, 1, angle);
                    batch.draw(pixel, x - nx, y - ny - 0.75f, 0, 0.75f, length, 1.5f, 1, 1, angle);

                    if (length >= 24f) {
                        float spacing = 72f;
                        int count = Math.max(1, (int) (length / spacing));
                        for (int k = 1; k <= count; k++) {
                            float t = k / (float) (count + 1);
                            float cx = x + dx * t;
                            float cy = y + dy * t;
                            drawChevron(cx + ux * 5f, cy + uy * 5f, angle, 6.5f, 1.8f, .62f, .96f, .95f, .95f);
                            drawChevron(cx - ux * 5f, cy - uy * 5f, angle + 180f, 6.5f, 1.8f, .62f, .96f, .95f, .95f);
                        }
                    }
                } else {
                    // One-way: single amber rail + animated directional chevrons flowing source -> target
                    batch.setColor(.04f, .06f, .1f, 1);
                    batch.draw(pixel, x, y - 3, 0, 3, length, 6, 1, 1, angle);
                    batch.setColor(.95f, .68f, .24f, .90f);
                    batch.draw(pixel, x, y - 1, 0, 1, length, 2, 1, 1, angle);

                    if (length >= 16f) {
                        float spacing = 44f;
                        float margin = 12f;
                        if (length <= spacing) {
                            float midX = x + dx * 0.5f;
                            float midY = y + dy * 0.5f;
                            drawChevron(midX, midY, angle, 8f, 2f, 1f, .92f, .55f, 1f);
                        } else {
                            float offset = (animationTime * 24f) % spacing;
                            for (float d = margin + offset; d < length - margin; d += spacing) {
                                drawChevron(x + ux * d, y + uy * d, angle, 8f, 2f, 1f, .92f, .55f, 1f);
                            }
                        }
                    }
                }
            }
        }
        drawActivePacketPulses(halfWidth, halfHeight);
        batch.setColor(1, 1, 1, 1);
    }

    private void drawChevron(float tipX, float tipY, float angle, float size, float thickness,
                             float r, float g, float b, float a) {
        float outlineThickness = thickness + 2f;
        float outlineSize = size + 2f;
        batch.setColor(.04f, .06f, .1f, 1f);
        batch.draw(pixel, tipX, tipY - outlineThickness * 0.5f, 0, outlineThickness * 0.5f, outlineSize, outlineThickness, 1, 1, angle + 145f);
        batch.draw(pixel, tipX, tipY - outlineThickness * 0.5f, 0, outlineThickness * 0.5f, outlineSize, outlineThickness, 1, 1, angle - 145f);
        batch.setColor(r, g, b, a);
        batch.draw(pixel, tipX, tipY - thickness * 0.5f, 0, thickness * 0.5f, size, thickness, 1, 1, angle + 145f);
        batch.draw(pixel, tipX, tipY - thickness * 0.5f, 0, thickness * 0.5f, size, thickness, 1, 1, angle - 145f);
    }

    private void advancePacketPulses() {
        float delta = Gdx.graphics == null ? 1f / 60f : Gdx.graphics.getDeltaTime();
        animationTime += Math.min(Math.max(delta, 0f), 0.1f);
        packetPulses.entrySet().removeIf(entry ->
                animationTime - entry.getValue().startedAt() >= PACKET_PULSE_SECONDS);
    }

    private void onPacketTransferred(GameEvent.PacketTransferred event) {
        var link = new DirectedLink(event.source(), event.destination());
        packetPulses.compute(link, (key, pulse) -> {
            float startedAt = pulse != null && animationTime - pulse.startedAt() < PACKET_PULSE_SECONDS
                    ? pulse.startedAt() : animationTime;
            return new PacketPulse(key.source(), key.destination(), event.resourceType(), startedAt);
        });
    }

    private void drawActivePacketPulses(float halfWidth, float halfHeight) {
        float minX = camera.position.x - halfWidth;
        float maxX = camera.position.x + halfWidth;
        float minY = camera.position.y - halfHeight;
        float maxY = camera.position.y + halfHeight;
        for (var pulse : packetPulses.values()) {
            var source = PositionComponent.mapper.get(pulse.source());
            var destination = PositionComponent.mapper.get(pulse.destination());
            if (source == null || destination == null || areNeighbors(source, destination)) continue;

            float progress = (animationTime - pulse.startedAt()) / PACKET_PULSE_SECONDS;
            drawPacketPulse(source, destination, progress, pulse.resourceType(), minX, maxX, minY, maxY);
        }
    }

    private void drawPacketPulse(PositionComponent source, PositionComponent destination, float progress,
                                 Optional<ResourceType> resourceType,
                                 float minX, float maxX, float minY, float maxY) {
        if (progress < 0f || progress >= 1f) return;

        float fromX = source.x + (source.width - GameConstants.TILE_WIDTH) / 2;
        float fromY = source.y + (source.height - GameConstants.TILE_HEIGHT) / 2;
        float toX = destination.x + (destination.width - GameConstants.TILE_WIDTH) / 2;
        float toY = destination.y + (destination.height - GameConstants.TILE_HEIGHT) / 2;
        float x = MathUtils.lerp(fromX, toX, progress);
        float y = MathUtils.lerp(fromY, toY, progress);
        if (x < minX || x > maxX || y < minY || y > maxY) return;
        float angle = MathUtils.atan2Deg(toY - fromY, toX - fromX);
        var color = resourceType.map(RESOURCE_PACKET_COLORS::get).orElse(OTHER_PACKET_COLOR);
        batch.setColor(color.r, color.g, color.b, .35f);
        batch.draw(pixel, x - 7, y - 3, 7, 3, 14, 6, 1, 1, angle);
        batch.setColor(color.r, color.g, color.b, .75f);
        batch.draw(pixel, x - 4, y - 1.5f, 4, 1.5f, 8, 3, 1, 1, angle);
    }

    private static Map<ResourceType, Color> createResourcePacketColors() {
        var colors = new EnumMap<ResourceType, Color>(ResourceType.class);
        colors.put(ResourceType.HARDWARE_SCRAP, new Color(.96f, .30f, .21f, 1f));
        colors.put(ResourceType.RAW_TRAFFIC, new Color(1f, .55f, .10f, 1f));
        colors.put(ResourceType.EXECUTABLE_CODE, new Color(1f, .86f, .14f, 1f));
        colors.put(ResourceType.CRYPTO_HASH, new Color(.62f, .82f, .12f, 1f));
        colors.put(ResourceType.SEALED_IDENTITIES, new Color(.12f, .84f, .30f, 1f));
        colors.put(ResourceType.RADAR_PULSE, new Color(.08f, .83f, .58f, 1f));
        colors.put(ResourceType.NOISE_BURST, new Color(.05f, .82f, .88f, 1f));
        colors.put(ResourceType.REPAIR_PATCH, new Color(.12f, .54f, 1f, 1f));
        colors.put(ResourceType.NOISE_CAPSULE, new Color(.20f, .28f, .96f, 1f));
        colors.put(ResourceType.METADATA, new Color(.46f, .18f, .92f, 1f));
        colors.put(ResourceType.COMPILED_SCRIPT, new Color(.78f, .16f, .94f, 1f));
        colors.put(ResourceType.MALWARE, new Color(.96f, .12f, .58f, 1f));
        colors.put(ResourceType.DECRYPTED_MINDS, new Color(1f, .40f, .72f, 1f));
        colors.put(ResourceType.PLATE, new Color(.72f, .77f, .84f, 1f));
        colors.put(ResourceType.WIRE, new Color(.12f, .69f, .94f, 1f));
        colors.put(ResourceType.COIL, new Color(.58f, .36f, .12f, 1f));
        colors.put(ResourceType.CIRCUIT_BOARD, new Color(.28f, .96f, .32f, 1f));
        colors.put(ResourceType.CAPACITOR, new Color(1f, .43f, .24f, 1f));
        colors.put(ResourceType.LOGIC_CHIP, new Color(.66f, .96f, .96f, 1f));
        colors.put(ResourceType.QUANTUM_CORE, new Color(.91f, .98f, .32f, 1f));
        for (var type : ResourceType.values()) {
            colors.computeIfAbsent(type, t -> {
                float hue = (t.ordinal() * 137.508f) % 360f;
                return new Color().fromHsv(hue, 0.78f, 0.94f);
            });
        }
        return Map.copyOf(colors);
    }

    @Override
    public void dispose() {
        packetTransferSubscription.close();
        packetPulses.clear();
    }

    private value record DirectedLink(Entity source, Entity destination) {}
    private value record PacketPulse(Entity source, Entity destination, Optional<ResourceType> resourceType,
                                     float startedAt) {}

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
