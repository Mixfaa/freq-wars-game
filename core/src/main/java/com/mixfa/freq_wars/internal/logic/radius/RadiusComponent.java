package com.mixfa.freq_wars.internal.logic.radius;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.internal.logic.core.function.FloatSupplier;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RadiusComponent implements Component {
    public final FloatSupplier supplier;

    public float radius() {
        return supplier.get();
    }


    public static RadiusComponent create(final float radius) {
        return new RadiusComponent(() -> radius);
    }

    public static RadiusComponent inTiles(int tiles) {
        return new RadiusComponent(() -> Utils.tileToGamePosX(tiles));
    }

    public static final ComponentMapper<RadiusComponent> mapper = ComponentMapper.getFor(RadiusComponent.class);
}