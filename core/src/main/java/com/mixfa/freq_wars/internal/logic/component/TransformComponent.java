package com.mixfa.freq_wars.internal.logic.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.internal.utils.GameConstants;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class TransformComponent implements Component {
    public float x;
    public float y;
    public float width;
    public float height;

    public TransformComponent(float x, float y) {
        this(x, y, GameConstants.TILE_WIDTH, GameConstants.TILE_HEIGHT);
    }

    public static final ComponentMapper<TransformComponent> mapper = ComponentMapper.getFor(TransformComponent.class);
}
