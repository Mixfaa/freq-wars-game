package com.mixfa.freq_wars.internal.logic.world;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.math.Vector2;
import com.mixfa.freq_wars.internal.logic.component.WorldMapComponent;
import com.mixfa.freq_wars.api.model.WorldMapComponentType;
import com.mixfa.freq_wars.internal.logic.system.WorldSystem;
import com.mixfa.freq_wars.internal.utils.FastNoiseLite;
import com.mixfa.freq_wars.internal.utils.GameConstants;
import com.mixfa.freq_wars.internal.utils.Vector2i;

import java.util.*;

public class WorldGenerator {
    private WorldGenerator() {
    }

    private static final Random random = new Random();

    public static void generateWorld(WorldSystem worldSystem) {
        generateWorld(worldSystem.getEngine(), GameConstants.WORLD_HEIGHT, GameConstants.WORLD_WIDTH, 5);
    }

    public static void generateWorld(Engine engine, int height, int width, int spawners) {
        var oreNoise = new FastNoiseLite(random.nextInt());
        oreNoise.SetNoiseType(FastNoiseLite.NoiseType.Cellular);
        oreNoise.SetFrequency(0.165f); // Размер островков
        oreNoise.SetCellularReturnType(FastNoiseLite.CellularReturnType.CellValue);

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
        var worldMap = new WorldMapComponentType[GameConstants.WORLD_WIDTH][GameConstants.WORLD_HEIGHT];

        var availableSpawnersPos = new ArrayList<int[]>();

        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++) {
                // Расстояние от центра (от 0.0 до 1.0)
                // Искажаем радиус, чтобы граница была интереснее
                float warp = warpNoise.GetNoise(x, y) * 0.15f;
                float dist = (Vector2.dst(x, y, centerX, centerY) / maxDist) + warp;

                WorldMapComponentType type = WorldMapComponentType.EMPTY;

                if (dist < 0.4f) {
                    // ВНУТРЕННЯЯ ЗОНА: Ресурсы
                    float cellValue = (oreNoise.GetNoise(x, y) + 1) / 2f;

                    if (cellValue > 0.92f)
                        type = WorldMapComponentType.ORE_GAMMA;
                    else if (cellValue > 0.85f)
                        type = WorldMapComponentType.ORE_BETA;
                    else if (cellValue > 0.77f)
                        type = WorldMapComponentType.ORE_ALPHA;

                } else {
                    // ВНЕШНЯЯ ЗОНА: Препятствия
                    float terrainValue = (terrainNoise.GetNoise(x, y) + 1) / 2f;

                    // Чем дальше к краю, тем выше шанс скал
                    if (terrainValue * (dist + 0.2f) > 0.65f)
                        type = WorldMapComponentType.OBSTACLE;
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

            worldMap[spawnerPos[0]][spawnerPos[1]] = WorldMapComponentType.ENEMY_SPAWNER;
            if ((++addedSpawners) == spawners) break;
        }

        worldMapComponent.init(worldMap, djikstraMapCenter);
    }

    public static boolean isInBounds(int x, int y) {
        return x >= 0 && x < GameConstants.WORLD_WIDTH && y >= 0 && y < GameConstants.WORLD_HEIGHT;
    }

    public static int[][] generateDjikstraMap(
            WorldMapComponentType[][] worldMap,
            Collection<Vector2i> targets
    ) {
        var djikstraMap = new int[GameConstants.WORLD_WIDTH][GameConstants.WORLD_HEIGHT];
        for (int[] row : djikstraMap)
            Arrays.fill(row, -1);

        for (var target : targets)
            djikstraMap[target.x()][target.y()] = 0;

        var queue = new ArrayDeque<>(targets);

        final var directions = new Vector2i[]{
                new Vector2i(0, 1),
                new Vector2i(1, 0),
                new Vector2i(-1, 0),
                new Vector2i(0, -1),
        };

        while (!queue.isEmpty()) {
            var point = queue.poll();

            for (Vector2i direction : directions) {
                var nextX = point.x() + direction.x();
                var nextY = point.y() + direction.y();

                if (!isInBounds(nextX, nextY)) continue;

                if (djikstraMap[nextX][nextY] == -1 && worldMap[nextX][nextY] != WorldMapComponentType.OBSTACLE) {
                    djikstraMap[nextX][nextY] = djikstraMap[point.x()][point.y()] + 1;
                    queue.add(new Vector2i(nextX, nextY));
                }
            }
        }

        return djikstraMap;
    }
}
