package com.mixfa.freq_wars.internal.logic.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.internal.utils.GameConstants;
import lombok.NonNull;

public class WorldMapComponent implements Component {
    public @NonNull com.mixfa.freq_wars.api.model.WorldMapComponentType[][] worldMap = new com.mixfa.freq_wars.api.model.WorldMapComponentType[0][0];
    public int[][] djikstraMapCenter =  new int[0][0];

    public void init(
            com.mixfa.freq_wars.api.model.WorldMapComponentType[][] worldMap,
            int[][] djikstraMapCenter
    ) {
        assert worldMap.length == GameConstants.WORLD_WIDTH;
        for (com.mixfa.freq_wars.api.model.WorldMapComponentType[] rows : worldMap)
            assert  rows.length == GameConstants.WORLD_HEIGHT;

        assert worldMap.length == djikstraMapCenter.length;
        for (int[] rows : djikstraMapCenter)
            assert  rows.length == GameConstants.WORLD_HEIGHT;

        this.worldMap = worldMap;
        this.djikstraMapCenter = djikstraMapCenter;
    }

    public static final ComponentMapper<WorldMapComponent> mapper = ComponentMapper.getFor(WorldMapComponent.class);
    public static final Family family = Family.one(WorldMapComponent.class).get();
}
