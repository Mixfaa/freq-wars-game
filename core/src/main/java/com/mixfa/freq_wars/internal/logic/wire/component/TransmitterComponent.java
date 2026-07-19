package com.mixfa.freq_wars.internal.logic.wire.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;

public class TransmitterComponent implements Component {
    public static final int RADIUS_TILES = 5;

    public TransmitterComponent() {}

    public static final ComponentMapper<TransmitterComponent> mapper = ComponentMapper
            .getFor(TransmitterComponent.class);
}
