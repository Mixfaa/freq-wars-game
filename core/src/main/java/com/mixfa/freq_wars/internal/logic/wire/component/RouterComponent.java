package com.mixfa.freq_wars.internal.logic.wire.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.model.control.Router;
import com.mixfa.freq_wars.api.model.control.NetworkStructure;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkNode;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RouterComponent implements Component {
    public final Router router;
    public final NetworkNode.RoutingNode routingNode;
    public NetworkStructure[] connectedEntities;

    public static final ComponentMapper<RouterComponent> mapper = ComponentMapper.getFor(RouterComponent.class);
}
