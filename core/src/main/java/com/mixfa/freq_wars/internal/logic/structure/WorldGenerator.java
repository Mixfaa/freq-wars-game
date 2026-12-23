package com.mixfa.freq_wars.internal.logic.structure;

import com.badlogic.gdx.math.Vector2;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.navigation.NavigationGrid;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.utils.FastNoiseLite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class WorldGenerator {
    private WorldGenerator() {
    }

    public static void generateWorld(WorldMapComponent worldMapComponent, int seed) {
        generateWorld(worldMapComponent, GameConstants.WORLD_HEIGHT, GameConstants.WORLD_WIDTH, 5, seed);
    }

    public static void generateWorld(WorldMapComponent worldMapComponent, int height, int width, int spawners, int seed) {
        var oreNoise = new FastNoiseLite(seed);
        oreNoise.SetNoiseType(FastNoiseLite.NoiseType.Cellular);
        oreNoise.SetFrequency(0.12f); // Размер островков (оптимально для кучности)
        oreNoise.SetCellularReturnType(FastNoiseLite.CellularReturnType.CellValue);

        var oreAmountNoise = new FastNoiseLite(seed);
        oreAmountNoise.SetNoiseType(FastNoiseLite.NoiseType.OpenSimplex2);
        oreAmountNoise.SetFrequency(0.08f); // Шум для определения количества руды в жиле

        var terrainNoise = new FastNoiseLite(seed);
        terrainNoise.SetNoiseType(FastNoiseLite.NoiseType.OpenSimplex2);
        terrainNoise.SetFrequency(0.06f); // Плотность скал

        // Шум для деформации круга (чтобы центр был "рваным")
        var warpNoise = new FastNoiseLite(seed);
        warpNoise.SetNoiseType(FastNoiseLite.NoiseType.OpenSimplex2);
        warpNoise.SetFrequency(0.02f);

        var centerX = width / 2;
        var centerY = height / 2;
        var maxDist = Math.min(centerX, centerY);

        var worldMap = new WorldMapTile[width][height];

        var availableSpawnersPos = new ArrayList<int[]>();

        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++) {
                // Расстояние от центра (от 0.0 до 1.0)
                // Искажаем радиус, чтобы граница была интереснее
                float warp = warpNoise.GetNoise(x, y) * 0.15f;
                float dist = (Vector2.dst(x, y, centerX, centerY) / maxDist) + warp;

                WorldMapTile type = WorldMapTile.empty();

                if (dist < 0.4f) {
                    float cellValue = (oreNoise.GetNoise(x, y) + 1) / 2f;

                    // Чем дальше от центра, тем меньше шанс на руду (в центре густо, по краям пусто)
                    float effectiveValue = cellValue - (dist * 0.6f);

                    if (effectiveValue > 0.55f) {
                        float amountNoise = (oreAmountNoise.GetNoise(x, y) + 1) / 2f;
                        float amount = 0.5f + (amountNoise * 1.5f); // Количество от 0.5 до 2

                        type = WorldMapTile.oreDeposit(effectiveValue > 0.71f
                                ? ResourceType.RAW_TRAFFIC : ResourceType.HARDWARE_SCRAP, amount);
                    }

                } else {
                    // ВНЕШНЯЯ ЗОНА: Препятствия
                    float terrainValue = (terrainNoise.GetNoise(x, y) + 1) / 2f;

                    // Чем дальше к краю, тем выше шанс скал
                    if (terrainValue * (dist + 0.2f) > 0.65f)
                        type = WorldMapTile.obstacle();
                    else if (dist > 0.95f)
                        availableSpawnersPos.add(new int[]{x, y});
                }

                worldMap[x][y] = type;
            }

        if (width == GameConstants.WORLD_WIDTH && height == GameConstants.WORLD_HEIGHT) {
            // Guarantee a starter line and walkable roads from the core to each outpost.
            worldMap[centerX][centerY] = WorldMapTile.empty();
            worldMap[centerX - 4][centerY] = WorldMapTile.oreDeposit(ResourceType.HARDWARE_SCRAP, 1);
            worldMap[centerX + 4][centerY] = WorldMapTile.oreDeposit(ResourceType.RAW_TRAFFIC, 1);
            for (var district : District.values()) {
                int x = centerX, y = centerY;
                while (x != district.x || y != district.y) {
                    x += Integer.signum(district.x - x);
                    y += Integer.signum(district.y - y);
                    if (worldMap[x][y].isObstacle()) worldMap[x][y] = WorldMapTile.empty();
                }
                for (int dx = -District.RADIUS; dx <= District.RADIUS; dx++)
                    for (int dy = -District.RADIUS; dy <= District.RADIUS; dy++) {
                        int distance = Math.max(Math.abs(dx), Math.abs(dy));
                        int tx = x + dx, ty = y + dy;
                        if (distance <= 2) worldMap[tx][ty] = WorldMapTile.empty();
                        else if (distance == 3 || oreNoise.GetNoise(tx, ty) > 0.35f)
                            worldMap[tx][ty] = WorldMapTile.oreDeposit(district.ore,
                                    2f + oreAmountNoise.GetNoise(tx, ty) * 0.5f);
                    }
            }
            availableSpawnersPos.removeIf(pos -> District.at(pos[0], pos[1]) != null);
        }

        var navigation = new NavigationGrid(worldMap);
        int center = navigation.tile(centerX, centerY);

        Collections.shuffle(availableSpawnersPos, new Random(seed));
        var addedSpawners = 0;
        for (int[] spawnerPos : availableSpawnersPos) {
            if (!navigation.reachable(center, navigation.tile(spawnerPos[0], spawnerPos[1]))) continue;

            worldMap[spawnerPos[0]][spawnerPos[1]] = WorldMapTile.enemySpawner();
            if ((++addedSpawners) == spawners) break;
        }

        worldMapComponent.init(worldMap, navigation, seed);
    }
}
