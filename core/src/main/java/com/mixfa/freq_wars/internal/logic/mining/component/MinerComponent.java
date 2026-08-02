package com.mixfa.freq_wars.internal.logic.mining.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.model.MinerLevel;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.TickClock;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;

import lombok.RequiredArgsConstructor;


public class MinerComponent implements Component {
    public MinerLevel level = MinerLevel.LEVEL_1;
    public final TickClock timer = TickClock.default2secTimer();
    public final ResourceType oreType;
    public final float amountSpeedMultiplier;

    public MinerComponent(WorldMapTile.OreDeposit oreDeposit) {
        this.oreType = oreDeposit.oreType;
        this.amountSpeedMultiplier = oreDeposit.amountSpeedMultiplier;
    }

    public static final ComponentMapper<MinerComponent> mapper = ComponentMapper.getFor(MinerComponent.class);
}
