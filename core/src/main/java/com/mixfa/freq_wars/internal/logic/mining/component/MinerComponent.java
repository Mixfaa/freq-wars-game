package com.mixfa.freq_wars.internal.logic.mining.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.model.MinerLevel;
import com.mixfa.freq_wars.api.model.TickTimer;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;

import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class MinerComponent implements Component {
    public MinerLevel level = MinerLevel.LEVEL_1;
    public final TickTimer timer = TickTimer.defaultTimer();
    public final WorldMapTile.OreDeposit oreDeposit;

    public static final ComponentMapper<MinerComponent> mapper = ComponentMapper.getFor(MinerComponent.class);
}
