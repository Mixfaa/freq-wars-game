package com.mixfa.freq_wars.internal.logic.wire;

import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.internal.logic.core.SimulationFeature;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;

/** Installs network topology and routing while exposing the topology model to dependent systems. */
public final class NetworkFeature implements SimulationFeature {
    private final GameEvents events;
    private final NetworkModel networkModel;

    public NetworkFeature(TokenTable tokens, GameEvents events, MapSystem mapSystem) {
        this.events = events;
        this.networkModel = new NetworkModel(tokens, events, mapSystem);
    }

    public NetworkModel model() {
        return networkModel;
    }

    @Override
    public void install(Engine engine) {
        engine.addSystem(networkModel);
        engine.addSystem(new NetworkRouterImpl(events, networkModel));
    }
}
