package com.mixfa.freq_wars.internal.logic.mining.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.carrotsearch.hppc.ObjectLongHashMap;
import com.mixfa.freq_wars.internal.logic.structure.District;
import com.mixfa.freq_wars.internal.logic.structure.component.OutpostComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.enumeration.MinerLevel;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.time.TickClock;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


public class MinerComponent implements Component {
    public MinerLevel level = MinerLevel.LEVEL_1;
    public final TickClock timer = TickClock.default2secTimer();
    public final List<DepositData> deposits = new ArrayList<>();

    public void production(Engine engine, Entity entity, ObjectLongHashMap<ResourceType> amounts) {
        var position = PositionComponent.mapper.get(entity);
        var district = District.at(position.tilePosX(), position.tilePosY());
        boolean boosted = district != null && OutpostComponent.online(engine, district);
        for (var deposit : deposits) {
            long base = (long) (level.extractionRate * deposit.amountSpeedMultipler());
            amounts.addTo(deposit.type(), boosted && district.ore == deposit.type() ? 2 * base : base);
        }
    }

    public record DepositData(
            ResourceType type,
            float amountSpeedMultipler
    ) {
    }

    public MinerComponent(WorldMapTile.OreDeposit oreDeposit) {
        deposits.add(new DepositData(
                oreDeposit.oreType,
                oreDeposit.amountSpeedMultiplier
        ));
    }

    public MinerComponent(Collection<WorldMapTile> tiles) {
        var side = Math.round(Math.sqrt(tiles.size()));

        if (tiles.size() != (side * side))
            throw new IllegalArgumentException("Ore deposits must have squared form");

        for (WorldMapTile tile : tiles)
            if (tile instanceof WorldMapTile.OreDeposit oreDeposit)
                deposits.add(new DepositData(
                        oreDeposit.oreType,
                        oreDeposit.amountSpeedMultiplier
                ));
    }

    public static final ComponentMapper<MinerComponent> mapper = ComponentMapper.getFor(MinerComponent.class);
}