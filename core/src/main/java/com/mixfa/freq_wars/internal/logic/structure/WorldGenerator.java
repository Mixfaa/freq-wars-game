package com.mixfa.freq_wars.internal.logic.structure;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.math.Vector2;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.logic.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.utils.FastNoiseLite;
import com.mixfa.freq_wars.internal.utils.Utils;
import com.mixfa.freq_wars.internal.utils.Vector2i;

import java.util.*;

public class WorldGenerator {
    private WorldGenerator() {
    }

    private static final Random random = new Random();

    public static void generateWorld(MapSystem worldSystem) {
        generateWorld(worldSystem.getEngine(), GameConstants.WORLD_HEIGHT, GameConstants.WORLD_WIDTH, 5);
    }

    public static void generateWorld(Engine engine, int height, int width, int spawners) {
        var oreNoise = new FastNoiseLite(random.nextInt());
        oreNoise.SetNoiseType(FastNoiseLite.NoiseType.Cellular);
        oreNoise.SetFrequency(0.12f); // Размер островков (оптимально для кучности)
        oreNoise.SetCellularReturnType(FastNoiseLite.CellularReturnType.CellValue);

        var oreAmountNoise = new FastNoiseLite(random.nextInt());
        oreAmountNoise.SetNoiseType(FastNoiseLite.NoiseType.OpenSimplex2);
        oreAmountNoise.SetFrequency(0.08f); // Шум для определения количества руды в жиле

        var terrainNoise = new FastNoiseLite(random.nextInt());
        terrainNoise.SetNoiseType(FastNoiseLite.NoiseType.OpenSimplex2);
        terrainNoise.SetFrequency(0.06f); // Плотность скал

        // Шум для деформации круга (чтобы центр был "рваным")
        var warpNoise = new FastNoiseLite(random.nextInt());
        warpNoise.SetNoiseType(FastNoiseLite.NoiseType.OpenSimplex2);
        warpNoise.SetFrequency(0.02f);

        var centerX = width / 2;
        var centerY = height / 2;
        var maxDist = Math.min(centerX, centerY);

        var worldMapEntity = engine.getEntitiesFor(Family.one(WorldMapComponent.class).get()).first();
        var worldMapComponent = WorldMapComponent.mapper.get(worldMapEntity);
        var worldMap = new WorldMapTile[GameConstants.WORLD_WIDTH][GameConstants.WORLD_HEIGHT];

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

                        if (effectiveValue > 0.9f) {
                            type = WorldMapTile.oreDeposit(ResourceType.SEALED_IDENTITIES, amount);
                        } else if (effectiveValue > 0.82f) {
                            type = WorldMapTile.oreDeposit(ResourceType.CRYPTO_HASH, amount);
                        } else if (effectiveValue > 0.73f) {
                            type = WorldMapTile.oreDeposit(ResourceType.EXECUTABLE_CODE, amount);
                        } else if (effectiveValue > 0.64f) {
                            type = WorldMapTile.oreDeposit(ResourceType.RAW_TRAFFIC, amount);
                        } else {
                            type = WorldMapTile.oreDeposit(ResourceType.HARDWARE_SCRAP, amount);
                        }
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

        var djikstraMapCenter = generateDjikstraMap(worldMap, List.of(new Vector2i(centerX, centerY)));

        Collections.shuffle(availableSpawnersPos, random);
        var addedSpawners = 0;
        for (int[] spawnerPos : availableSpawnersPos) {
            if (djikstraMapCenter[spawnerPos[0]][spawnerPos[1]] == -1) continue;

            worldMap[spawnerPos[0]][spawnerPos[1]] = WorldMapTile.enemySpawner();
            if ((++addedSpawners) == spawners) break;
        }

        worldMapComponent.init(worldMap, djikstraMapCenter);
    }

    public static boolean isInWorldBounds(int x, int y) {
        return x >= 0 && x < GameConstants.WORLD_WIDTH && y >= 0 && y < GameConstants.WORLD_HEIGHT;
    }

    public static int[][] generateDjikstraMap(
            WorldMapTile[][] worldMap,
            Collection<Vector2i> targets
    ) {
        var djikstraMap = new int[GameConstants.WORLD_WIDTH][GameConstants.WORLD_HEIGHT];
        for (int[] row : djikstraMap)
            Arrays.fill(row, -1);

        for (var target : targets)
            djikstraMap[target.x()][target.y()] = 0;

        var queue = new ArrayDeque<>(targets);
 
        while (!queue.isEmpty()) {
            var point = queue.poll();

            for (var direction : Utils.STRAIGHT_DIRECTIONS) {
                var nextX = point.x() + direction[0];
                var nextY = point.y() + direction[1];

                if (!isInWorldBounds(nextX, nextY)) continue;

                if (djikstraMap[nextX][nextY] == -1 && !worldMap[nextX][nextY].isObstacle()) {
                    djikstraMap[nextX][nextY] = djikstraMap[point.x()][point.y()] + 1;
                    queue.add(new Vector2i(nextX, nextY));
                }
            }
        }

        return djikstraMap;
    }
}
