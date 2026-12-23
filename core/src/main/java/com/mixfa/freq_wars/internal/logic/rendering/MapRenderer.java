package com.mixfa.freq_wars.internal.logic.rendering;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.District;
import com.mixfa.freq_wars.internal.logic.structure.component.OutpostComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;

import java.util.EnumMap;

import static com.mixfa.freq_wars.api.core.GameConstants.*;

final class MapRenderer {
    private final MapSystem map;
    private final OrthographicCamera camera;
    private final SpriteBatch batch;
    private final TextureRegion[] floors, cliffs;
    private final TextureRegion spawn, pixel;
    private final EnumMap<ResourceType, TextureRegion[]> veins = new EnumMap<>(ResourceType.class);

    MapRenderer(MapSystem map, OrthographicCamera camera, SpriteBatch batch, AtlasManagerSystem atlas) {
        this.map = map;
        this.camera = camera;
        this.batch = batch;
        floors = variants(atlas, "floor", 16);
        cliffs = variants(atlas, "cliff", 16);
        spawn = atlas.findRegion("spawn");
        pixel = atlas.findRegion("pixel");
        for (ResourceType type : ResourceType.values())
            if (atlas.findRegion(type.name() + "0") != null)
                veins.put(type, variants(atlas, type.name(), 8));
    }

    private static TextureRegion[] variants(AtlasManagerSystem atlas, String prefix, int count) {
        var result = new TextureRegion[count];
        for (int i = 0; i < count; i++) result[i] = atlas.findRegion(prefix + i);
        return result;
    }

    static int exposedEdges(WorldMapTile[][] world, int x, int y) {
        int mask = 0;
        if (y + 1 == world[x].length || !world[x][y + 1].isObstacle()) mask |= 1;
        if (x + 1 == world.length || !world[x + 1][y].isObstacle()) mask |= 2;
        if (y == 0 || !world[x][y - 1].isObstacle()) mask |= 4;
        if (x == 0 || !world[x - 1][y].isObstacle()) mask |= 8;
        return mask;
    }

    void render() {
        var world = map.getWorldMap();
        if (world.length == 0) return;
        float halfWidth = camera.viewportWidth * camera.zoom / 2;
        float halfHeight = camera.viewportHeight * camera.zoom / 2;
        int startX = Math.max(0, (int) ((camera.position.x - halfWidth) / TILE_WIDTH));
        int startY = Math.max(0, (int) ((camera.position.y - halfHeight) / TILE_HEIGHT));
        int endX = Math.min(world.length, (int) ((camera.position.x + halfWidth) / TILE_WIDTH) + 1);
        int endY = Math.min(world[0].length, (int) ((camera.position.y + halfHeight) / TILE_HEIGHT) + 1);
        int seed = map.getWorldMapComponent().seed;
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        try {
            for (int y = startY; y < endY; y++) {
                for (int x = startX; x < endX; x++) {
                    var tile = world[x][y];
                    int px = x * TILE_WIDTH, py = y * TILE_HEIGHT;
                    if (tile.isObstacle()) {
                        batch.draw(cliffs[exposedEdges(world, x, y)], px, py);
                        continue;
                    }
                    int hash = (x * 73856093 ^ y * 19349663 ^ seed) * 0x9e3779b9;
                    batch.draw(floors[hash >>> 28], px, py);
                    if (tile instanceof WorldMapTile.OreDeposit ore) {
                        var variants = veins.getOrDefault(ore.oreType, veins.get(ResourceType.HARDWARE_SCRAP));
                        int density = ore.amountSpeedMultiplier < 1 ? 0 : 4;
                        batch.draw(variants[density + ((hash >>> 16) & 3)], px, py);
                    } else if (tile.isEnemySpawner()) {
                        batch.draw(spawn, px, py);
                    }
                }
            }
            // Short dashes keep the edge visible across both cliffs and ore.
            for (var district : District.values()) {
                int x = district.x - District.RADIUS, y = district.y - District.RADIUS;
                int side = District.RADIUS * 2 + 1;
                if (x >= endX || y >= endY || x + side < startX || y + side < startY) continue;
                if (OutpostComponent.online(map.getEngine(), district)) batch.setColor(.34f, 1, .53f, .85f);
                else batch.setColor(1, .75f, .39f, .85f);
                for (int i = 0; i < side; i++) {
                    int px = (x + i) * TILE_WIDTH + 5, py = (y + i) * TILE_HEIGHT + 5;
                    batch.draw(pixel, px, y * TILE_HEIGHT, TILE_WIDTH - 10, 2);
                    batch.draw(pixel, px, (y + side) * TILE_HEIGHT - 2, TILE_WIDTH - 10, 2);
                    batch.draw(pixel, x * TILE_WIDTH, py, 2, TILE_HEIGHT - 10);
                    batch.draw(pixel, (x + side) * TILE_WIDTH - 2, py, 2, TILE_HEIGHT - 10);
                }
            }
        } finally {
            batch.setColor(1, 1, 1, 1);
            batch.end();
        }
    }
}
