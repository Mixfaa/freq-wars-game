package com.mixfa.freq_wars.internal.logic.map.component;

import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.navigation.NavigationGrid;
import com.mixfa.freq_wars.internal.utils.Vector2i;
import lombok.NonNull;

import java.util.ArrayList;

public class WorldMapComponent {
    public @NonNull WorldMapTile[][] worldMap = new WorldMapTile[0][0];
    private NavigationGrid navigation = new NavigationGrid(worldMap);
    public Vector2i[] spawners;
    public int seed;

    public NavigationGrid navigation() {
        return navigation;
    }

    /** Rebuild after editing obstacle tiles in place. Occupancy changes do not affect routing. */
    public void terrainChanged() {
        navigation = new NavigationGrid(worldMap);
    }

    public void init(WorldMapTile[][] worldMap, int seed) {
        init(worldMap, new NavigationGrid(worldMap), seed);
    }

    public void init(WorldMapTile[][] worldMap, NavigationGrid navigation, int seed) {
        this.worldMap = worldMap;
        this.navigation = navigation;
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
}
