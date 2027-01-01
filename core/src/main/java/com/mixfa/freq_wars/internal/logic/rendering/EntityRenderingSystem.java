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
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;
import com.mixfa.freq_wars.internal.logic.enemy.component.EnemyComponent;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.wire.model.LinkRoutes;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import java.util.Arrays;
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
    private final NetworkModel network;
    private final AtlasManagerSystem atlas;
    private final EnumMap<StructureType, TextureRegion> sprites = new EnumMap<>(StructureType.class);
    private final TextureRegion pixel;
    private final TextureRegion[] drills = new TextureRegion[AnimationSystem.DRILL_FRAMES];
    private final Map<DirectedLink, PacketPulse> packetPulses = new HashMap<>();
    private final GameEvents.Subscription packetTransferSubscription;
    private final LinkPath linkPath = new LinkPath();
    private final LinkPath.Sample pathSample = new LinkPath.Sample();
    private float[] railX = new float[16];
    private float[] railY = new float[16];
    private float animationTime;

    public EntityRenderingSystem(Engine engine, OrthographicCamera orthographicCamera, SpriteBatch batch,
                                 GameEvents events) {
        entities = engine.getEntitiesFor(Family.all(PositionComponent.class)
                .one(StructureComponent.class, EnemyComponent.class, PlayerComponent.class).get());
        nodes = engine.getEntitiesFor(Family.all(StructureComponent.class, PositionComponent.class).get());
        atlas = engine.getSystem(AtlasManagerSystem.class);
        for (var type : StructureType.values()) sprites.put(type, atlas.findRegion(StructureDefinition.of(type).sprite));
        power = engine.getSystem(PowerSystem.class);
        network = engine.getSystem(NetworkModel.class);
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
        LinkRoutes routes = network == null ? null : network.linkRoutes();
        for (var node : nodes) {
            var source = StructureComponent.mapper.get(node).structControl;
            var a = PositionComponent.mapper.get(node);
            var outputs = source.ports().outputs();
            for (int i = 0; i < outputs.size(); i++) {
                var target = outputs.get(i);
                boolean bidirectional = target.ports().canSendTo(source);
                if (bidirectional && source.id() >= target.id()) continue;
                var b = PositionComponent.mapper.get(target.entity);
                if (b == null) continue;
                if (LinkPath.areNeighbors(a, b)) continue;
                if (!linkPath.route(source.id(), a, target.id(), b, routes)) continue;
                if (linkPath.minX() > camera.position.x + halfWidth ||
                        linkPath.maxX() < camera.position.x - halfWidth ||
                        linkPath.minY() > camera.position.y + halfHeight ||
                        linkPath.maxY() < camera.position.y - halfHeight) continue;
                float totalLength = linkPath.totalLength();
                int points = linkPath.pointCount();
                if (bidirectional) {
                    // Bidirectional: dual parallel cyan rails + opposing chevrons
                    ensureRailCapacity(points);
                    batch.setColor(.04f, .06f, .1f, 1);
                    drawOrthogonalStroke(linkPath.xs(), linkPath.ys(), points, 4f);
                    batch.setColor(.32f, .85f, .84f, .85f);
                    linkPath.offsetPolyline(1.5f, railX, railY);
                    drawOrthogonalStroke(railX, railY, points, 0.75f);
                    linkPath.offsetPolyline(-1.5f, railX, railY);
                    drawOrthogonalStroke(railX, railY, points, 0.75f);

                    drawBidirectionalChevrons(a, b);
                } else {
                    // One-way: single amber rail + animated directional chevrons flowing source -> target
                    batch.setColor(.04f, .06f, .1f, 1);
                    drawOrthogonalStroke(linkPath.xs(), linkPath.ys(), points, 3f);
                    batch.setColor(.95f, .68f, .24f, .90f);
                    drawOrthogonalStroke(linkPath.xs(), linkPath.ys(), points, 1f);

                    if (totalLength >= 16f) {
                        float spacing = 44f;
                        float margin = 12f;
                        if (totalLength <= spacing) {
                            linkPath.sampleAt(totalLength * 0.5f, pathSample);
                            drawChevron(pathSample.x, pathSample.y, pathSample.angle, 8f, 2f, 1f, .92f, .55f, 1f);
                        } else {
                            float offset = (animationTime * 24f) % spacing;
                            for (float d = margin + offset; d < totalLength - margin; d += spacing) {
                                linkPath.sampleAt(d, pathSample);
                                drawChevron(pathSample.x, pathSample.y, pathSample.angle, 8f, 2f, 1f, .92f, .55f, 1f);
                            }
                        }
                    }
                }
            }
        }
        drawActivePacketPulses(halfWidth, halfHeight);
        batch.setColor(1, 1, 1, 1);
    }

    private void ensureRailCapacity(int needed) {
        if (needed <= railX.length) return;
        int next = Math.max(needed, railX.length * 2);
        railX = Arrays.copyOf(railX, next);
        railY = Arrays.copyOf(railY, next);
    }

    private void drawOrthogonalStroke(float[] xs, float[] ys, int count, float halfWidth) {
        int segCount = count - 1;
        for (int s = 0; s < segCount; s++) {
            float x0 = xs[s];
            float y0 = ys[s];
            float x1 = xs[s + 1];
            float y1 = ys[s + 1];
            float dx = x1 - x0;
            float dy = y1 - y0;
            if (Math.abs(dx) >= Math.abs(dy)) {
                float dir = Math.signum(dx);
                float sx = x0 + (s > 0 ? dir * halfWidth : 0f);
                float ex = x1 + (s < segCount - 1 ? dir * halfWidth : 0f);
                batch.draw(pixel, Math.min(sx, ex), y0 - halfWidth, Math.abs(ex - sx), halfWidth * 2f);
            } else {
                float dir = Math.signum(dy);
                float sy = y0 + (s > 0 ? dir * halfWidth : 0f);
                float ey = y1 + (s < segCount - 1 ? dir * halfWidth : 0f);
                batch.draw(pixel, x0 - halfWidth, Math.min(sy, ey), halfWidth * 2f, Math.abs(ey - sy));
            }
        }
    }

    private void drawBidirectionalChevrons(PositionComponent a, PositionComponent b) {
        int segCount = linkPath.segmentCount();
        float[] xs = linkPath.xs();
        float[] ys = linkPath.ys();
        for (int s = 0; s < segCount; s++) {
            float x0 = xs[s];
            float y0 = ys[s];
            float dx = xs[s + 1] - x0;
            float dy = ys[s + 1] - y0;
            float segLen = Math.abs(dx) + Math.abs(dy);
            float ux = Math.signum(dx);
            float uy = Math.signum(dy);
            float startClear = s == 0 ? structureInset(a, x0, y0, ux, uy) : 8f;
            float endClear = s == segCount - 1 ? structureInset(b, xs[s + 1], ys[s + 1], -ux, -uy) : 8f;
            float usable = segLen - startClear - endClear;
            if (usable < 16f) continue;

            float angle = LinkPath.axisAngle(ux, uy);
            int count = Math.max(1, (int) (usable / 72f));
            for (int k = 1; k <= count; k++) {
                float d = startClear + usable * (k / (float) (count + 1));
                float cx = x0 + ux * d;
                float cy = y0 + uy * d;
                drawChevron(cx + ux * 5f, cy + uy * 5f, angle, 6.5f, 1.8f, .62f, .96f, .95f, .95f);
                drawChevron(cx - ux * 5f, cy - uy * 5f, angle + 180f, 6.5f, 1.8f, .62f, .96f, .95f, .95f);
            }
        }
    }

    private static float structureInset(PositionComponent pos, float anchorX, float anchorY, float dirX, float dirY) {
        float left = pos.x - GameConstants.TILE_WIDTH_HALF;
        float bottom = pos.y - GameConstants.TILE_HEIGHT_HALF;
        if (dirX > 0f) return Math.max(GameConstants.TILE_WIDTH_HALF, left + pos.width - anchorX);
        if (dirX < 0f) return Math.max(GameConstants.TILE_WIDTH_HALF, anchorX - left);
        if (dirY > 0f) return Math.max(GameConstants.TILE_HEIGHT_HALF, bottom + pos.height - anchorY);
        return Math.max(GameConstants.TILE_HEIGHT_HALF, anchorY - bottom);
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
        LinkRoutes routes = network == null ? null : network.linkRoutes();
        for (var pulse : packetPulses.values()) {
            var source = PositionComponent.mapper.get(pulse.source());
            var destination = PositionComponent.mapper.get(pulse.destination());
            if (source == null || destination == null || LinkPath.areNeighbors(source, destination)) continue;

            float progress = (animationTime - pulse.startedAt()) / PACKET_PULSE_SECONDS;
            drawPacketPulse(Flags.extractId(pulse.source().flags), source,
                    Flags.extractId(pulse.destination().flags), destination,
                    routes, progress, pulse.resourceType(), minX, maxX, minY, maxY);
        }
    }

    private void drawPacketPulse(int sourceId, PositionComponent source,
                                 int destId, PositionComponent destination,
                                 LinkRoutes routes, float progress,
                                 Optional<ResourceType> resourceType,
                                 float minX, float maxX, float minY, float maxY) {
        if (progress < 0f || progress >= 1f) return;
        if (!linkPath.route(sourceId, source, destId, destination, routes)) return;

        linkPath.sampleAt(progress * linkPath.totalLength(), pathSample);
        float x = pathSample.x;
        float y = pathSample.y;
        if (x < minX || x > maxX || y < minY || y > maxY) return;
        float angle = pathSample.angle;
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
