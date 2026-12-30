package com.mixfa.freq_wars.internal.logic.mining;

import com.badlogic.ashley.core.Engine;
import com.carrotsearch.hppc.ObjectLongHashMap;
import com.mixfa.freq_wars.api.enumeration.MinerLevel;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.core.Simulation;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;
import com.mixfa.freq_wars.internal.logic.core.impl.WebSocketLoggerImpl;
import com.mixfa.freq_wars.internal.logic.industry.PowerComponent;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.ui.NotificationDisplay;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BigMinerBalanceTest {
    @Test
    void bigMinersUseDiminishingAreaEfficiencyAndScaledCostAndPower() {
        var engine = new Engine();
        try (var sim = new Simulation(engine, new NotificationDisplay(), new WebSocketLoggerImpl())) {
            sim.reset(7);
            var map = engine.getSystem(MapSystem.class);
            var storage = engine.getSystem(CloudStorageSystem.class);
            var grid = map.getWorldMap();

            for (int x = 50; x < 60; x++) {
                for (int y = 50; y < 60; y++) {
                    grid[x][y] = WorldMapTile.oreDeposit(ResourceType.HARDWARE_SCRAP, 1.0f);
                }
            }

            long before = storage.resourcesUnsafe().get(ResourceType.HARDWARE_SCRAP);
            sim.game.deployMiner(50, 50, ctrl -> new com.mixfa.freq_wars.api.core.Structure() {});
            assertEquals(before - 10L, storage.resourcesUnsafe().get(ResourceType.HARDWARE_SCRAP));

            sim.game.deployBigMiner(52, 50, 2, ctrl -> new com.mixfa.freq_wars.api.core.Structure() {});
            assertEquals(before - 10L - 35L, storage.resourcesUnsafe().get(ResourceType.HARDWARE_SCRAP));

            sim.game.deployBigMiner(55, 50, 3, ctrl -> new com.mixfa.freq_wars.api.core.Structure() {});
            assertEquals(before - 10L - 35L - 75L, storage.resourcesUnsafe().get(ResourceType.HARDWARE_SCRAP));

            var e1 = map.findEntity(50, 50);
            var e2 = map.findEntity(52, 50);
            var e3 = map.findEntity(55, 50);

            assertEquals(8, e1.getComponent(PowerComponent.Consumer.class).kilowatts());
            assertEquals(16, e2.getComponent(PowerComponent.Consumer.class).kilowatts());
            assertEquals(24, e3.getComponent(PowerComponent.Consumer.class).kilowatts());

            var out1 = new ObjectLongHashMap<ResourceType>();
            var out2 = new ObjectLongHashMap<ResourceType>();
            var out3 = new ObjectLongHashMap<ResourceType>();
            MinerComponent.mapper.get(e1).production(engine, e1, out1);
            MinerComponent.mapper.get(e2).production(engine, e2, out2);
            MinerComponent.mapper.get(e3).production(engine, e3, out3);

            assertEquals(10L, out1.get(ResourceType.HARDWARE_SCRAP));
            assertEquals(18L, out2.get(ResourceType.HARDWARE_SCRAP));
            assertEquals(27L, out3.get(ResourceType.HARDWARE_SCRAP));

            // Upgraded 3x3 L2 and L3 scale smoothly rather than 5x/10x jumps.
            MinerComponent.mapper.get(e3).level = MinerLevel.LEVEL_2;
            out3.clear();
            MinerComponent.mapper.get(e3).production(engine, e3, out3);
            assertEquals(49L, out3.get(ResourceType.HARDWARE_SCRAP));

            MinerComponent.mapper.get(e3).level = MinerLevel.LEVEL_3;
            out3.clear();
            MinerComponent.mapper.get(e3).production(engine, e3, out3);
            assertEquals(81L, out3.get(ResourceType.HARDWARE_SCRAP));

            assertEquals(16, StructureDefinition.minerPowerKw(2));
            assertEquals(24, StructureDefinition.minerPowerKw(3));
        }
    }
}
