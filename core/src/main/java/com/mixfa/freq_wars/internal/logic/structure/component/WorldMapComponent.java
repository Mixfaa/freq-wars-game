package com.mixfa.freq_wars.internal.logic.structure.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.GameConstants;
import com.mixfa.freq_wars.internal.utils.Vector2i;
import lombok.NonNull;

import java.util.ArrayList;

public class WorldMapComponent implements Component {
    public @NonNull WorldMapTile[][] worldMap = new WorldMapTile[0][0];
    public int[][] djikstraMapCenter = new int[0][0];
    public Vector2i[] spawners;
    public int seed;

    public void init(
            WorldMapTile[][] worldMap,
            int[][] djikstraMapCenter,
            int seed
    ) {
        assert worldMap.length == GameConstants.WORLD_WIDTH;
        for (WorldMapTile[] rows : worldMap)
            assert rows.length == GameConstants.WORLD_HEIGHT;

        assert worldMap.length == djikstraMapCenter.length;
        for (int[] rows : djikstraMapCenter)
            assert rows.length == GameConstants.WORLD_HEIGHT;

        this.worldMap = worldMap;
        this.djikstraMapCenter = djikstraMapCenter;

        var spawners = new ArrayList<Vector2i>();
        for (int x = 0; x < this.worldMap.length; x++) {
            for (int y = 0; y < this.worldMap[x].length; y++) {
                var tile = this.worldMap[x][y];
                if (!tile.isEnemySpawner())
                    continue;

                spawners.add(new Vector2i(x, y));
            }
        }

        this.spawners = spawners.toArray(Vector2i[]::new);
        this.seed = seed;
    }

    public static final ComponentMapper<WorldMapComponent> mapper = ComponentMapper.getFor(WorldMapComponent.class);
    public static final Family family = Family.one(WorldMapComponent.class).get();
}