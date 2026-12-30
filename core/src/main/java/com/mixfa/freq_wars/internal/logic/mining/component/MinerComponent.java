package com.mixfa.freq_wars.internal.logic.mining.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.carrotsearch.hppc.ObjectLongHashMap;
import com.mixfa.freq_wars.internal.logic.map.District;
import com.mixfa.freq_wars.internal.logic.map.component.OutpostComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.MinerLevel;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.time.TickClock;
import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;


public class MinerComponent implements Component {
    public MinerLevel level = MinerLevel.LEVEL_1;
    public final TickClock timer = TickClock.default2secTimer();
    public final List<DepositData> deposits = new ArrayList<>();

    public static float areaEfficiency(int side) {
        return switch (side) {
            case 1 -> 1.0f;
            case 2 -> 0.45f;
            case 3 -> 0.30f;
            default -> 1.0f / Math.max(1, side);
        };
    }

    public static int sideOf(Entity entity) {
        var position = PositionComponent.mapper.get(entity);
        if (position == null) return 1;
        return Math.max(1, Math.round(position.width / GameConstants.TILE_WIDTH));
    }

    public void production(Engine engine, Entity entity, ObjectLongHashMap<ResourceType> amounts) {
        var position = PositionComponent.mapper.get(entity);
        var district = District.at(position.tilePosX(), position.tilePosY());
        boolean boosted = district != null && OutpostComponent.online(engine, district);
        int side = sideOf(entity);
        if (side <= 1) {
            for (var deposit : deposits) {
                long base = (long) (level.extractionRate * deposit.amountSpeedMultipler());
                amounts.addTo(deposit.type(), boosted && district.ore == deposit.type() ? 2 * base : base);
            }
            return;
        }
        float efficiency = areaEfficiency(side);
        var totals = new EnumMap<ResourceType, Double>(ResourceType.class);
        for (var deposit : deposits) {
            double base = level.extractionRate * deposit.amountSpeedMultipler() * efficiency;
            if (boosted && district.ore == deposit.type()) base *= 2.0;
            totals.merge(deposit.type(), base, Double::sum);
        }
        totals.forEach((type, value) -> {
            long amount = Math.max(1L, Math.round(value));
            amounts.addTo(type, amount);
        });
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
