package com.mixfa.freq_wars.internal.logic.wire.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.model.control.Router;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkNode;

public class TransmitterComponent implements Component {
    public static final int RADIUS_TILES = 5;
    public final Router router;
    public final NetworkNode.SourceNode sourceNode;

    public TransmitterComponent(Router router, NetworkNode.SourceNode sourceNode) {
        this.router = router;
        this.sourceNode = sourceNode;
    }

    public static final ComponentMapper<TransmitterComponent> mapper = ComponentMapper.getFor(TransmitterComponent.class);
}
