package com.mixfa.freq_wars.internal.logic.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.internal.utils.GameConstants;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
public class TileComponent implements Component {
    public int x;
    public int y;

    public static final ComponentMapper<TileComponent> mapper = ComponentMapper.getFor(TileComponent.class);
    public static final Family family = Family.all(TileComponent.class).get();
}
