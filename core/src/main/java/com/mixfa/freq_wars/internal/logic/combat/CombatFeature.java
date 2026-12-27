package com.mixfa.freq_wars.internal.logic.combat;

import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.internal.logic.animation.AnimationSystem;
import com.mixfa.freq_wars.internal.logic.core.SimulationFeature;
import com.mixfa.freq_wars.internal.logic.damage.DamageSystem;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.player.PlayerSystem;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import com.mixfa.freq_wars.internal.logic.weapon.WeaponSystem;

/** Installs the combat systems and their event-driven animation response in simulation order. */
public final class CombatFeature implements SimulationFeature {
    private final GameEvents events;
    private final PlayerSystem playerSystem;
    private final WorldSpatialIndex spatial;

    public CombatFeature(GameEvents events, PlayerSystem playerSystem, WorldSpatialIndex spatial) {
        this.events = events;
        this.playerSystem = playerSystem;
        this.spatial = spatial;
    }

    @Override
    public void install(Engine engine) {
        engine.addSystem(new WeaponSystem(events, playerSystem, spatial));
        engine.addSystem(new AnimationSystem(events));
        engine.addSystem(new DamageSystem(spatial));
    }
}
