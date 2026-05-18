package com.mixfa.freq_wars.internal.logic.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.graphics.Color;
import com.mixfa.freq_wars.internal.utils.GameConstants;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

public class WorldMapComponent implements Component {
    public @NonNull WorldMapComponent.Type[][] worldMap = new WorldMapComponent.Type[0][0];
    public int[][] djikstraMapCenter =  new int[0][0];

    public void init(
            WorldMapComponent.Type[][] worldMap,
            int[][] djikstraMapCenter
    ) {
        assert worldMap.length == GameConstants.WORLD_WIDTH;
        for (Type[] rows : worldMap)
            assert  rows.length == GameConstants.WORLD_HEIGHT;

        assert worldMap.length == djikstraMapCenter.length;
        for (int[] rows : djikstraMapCenter)
            assert  rows.length == GameConstants.WORLD_HEIGHT;

        this.worldMap = worldMap;
        this.djikstraMapCenter = djikstraMapCenter;
    }

    @RequiredArgsConstructor
    @Getter
    @Accessors(fluent = true)
    public enum Type {
        EMPTY(0.1f, 0.1f, 0.15f, 1),
        ENEMY_SPAWNER(0.35f, 0.1f, 0.1f, 1),
        OBSTACLE(0.35f, 0.35f, 0.35f, 1),
        ORE_ALPHA(0.2f, 0.8f, 0.2f, 1),
        ORE_BETA(0.2f, 0.2f, 0.8f, 1),
        ORE_GAMMA(0.8f, 0.2f, 0.2f, 1);

        private final Color color;

        Type(float r, float g, float b, float a) {
            this(new Color(r, g, b, a));
        }
    }

    public static final ComponentMapper<WorldMapComponent> mapper = ComponentMapper.getFor(WorldMapComponent.class);
    public static final Family family = Family.one(WorldMapComponent.class).get();
}
