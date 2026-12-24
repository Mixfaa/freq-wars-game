package com.mixfa.freq_wars.internal.logic.resource;

import com.mixfa.freq_wars.internal.logic.events.GameEvents;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.RecoverableAction;
import com.mixfa.freq_wars.api.RecoverableGameException;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.*;
import com.mixfa.freq_wars.api.logic.Context;
import com.mixfa.freq_wars.api.logic.Terminators;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.api.time.TickClock;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.core.impl.GameImpl;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.WorldGenerator;
import com.mixfa.freq_wars.internal.logic.structure.District;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.ui.NotificationDisplay;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RecoveryTest {
    @Test
    void recoveryPaysOnceAndRequiresALiveProcessor() {
        var engine = new Engine();
        var storage = new CloudStorageSystem(null, null, null) {
            boolean funded;
            int payments;
            @Override public void tryPayFor(StructurePrice price) {
                assertSame(StructurePrice.INSTALL_MODULE, price);
                if (!funded) throw new GameException("Insufficient funds");
                payments++;
            }
        };
        engine.addSystem(new ResourceProcessingSystem(null, new StructureUpdateSystem(null, storage), storage));
        var entity = new Entity().add(HealthComponent.forProcessor()).add(PositionComponent.entity(0, 0))
                .add(new StructureComponent(StructureType.PROCESSOR, null, null, null, null));
        var processor = new ResourceProcessorComponent(entity);
        engine.addEntity(entity.add(processor));
        processor.setResourceConversion(ResourceConversion.PARSE_RAW_TRAFFIC);
        var recipe = ResourceConversion.COMPILE_SCRIPT;
        var error = assertThrows(RecoverableGameException.class, () -> processor.resourceProcessingUnit.setConversion(recipe));
        var install = error.getActions().getFirst().action();
        assertThrows(GameException.class, install::run);
        assertSame(ResourceConversion.PARSE_RAW_TRAFFIC, processor.resourceConversion());
        storage.funded = true;
        install.run();
        assertSame(recipe, processor.resourceConversion());
        assertSame(recipe.requiredModule(), processor.processingModule);
        assertEquals(recipe.input(), processor.conversionInputs);
        assertEquals(1, storage.payments);
        engine.removeEntity(entity);
        assertThrows(GameException.class, install::run);
        assertEquals(1, storage.payments);
    }

    @Test
    void balancingNotificationRepairsOnlyOnceAndKeepsToken() {
        var display = new NotificationDisplay() {
            RecoverableAction repair;
            @Override public void add(String title, String message, NotificationType type, List<RecoverableAction> actions) {
                repair = actions.getFirst();
            }
        };
        var engine = new Engine();
        engine.addSystem(new NetworkModel(new TokenTable(), new GameEvents()));
        GameCtx.initialize(new GameImpl(engine, null, null, display, engine.getSystem(NetworkModel.class).getEvents()), null);
        try {
            var entity = new Entity().add(PositionComponent.entity(0, 0)).add(NameComponent.named("test"));
            var control = new StructureControlImpl(entity, null, null);
            var context = new Context.ContextImpl(control, null, false);
            var token = new TokenTable().createToken(ResourceType.RAW_TRAFFIC, 1, 10);
            assertSame(token, Terminators.BalancingSender.instance.apply(token, context));
            display.repair.action().run();
            display.repair.action().run();
            assertEquals(1, control.data().size());
            assertNotNull(control.findFirstDataOfClass(NetworkStructData.BalancingData.class));
            assertEquals(10, token.amount());
        } finally {
            GameCtx.clear();
        }
    }

    @Test
    void consumablesOnlyPowerTheirAssignedStructures() {
        var supplies = EnumSet.noneOf(ResourceType.class);
        for (var inputs : ResourceConsumerComponent.operatingInputs.values()) {
            assertEquals(1, inputs.size());
            var supply = inputs.keySet().iterator().next();
            assertTrue(supply.isConsumable());
            assertTrue(supplies.add(supply));
            boolean produced = false;
            for (var recipe : ResourceConversion.values()) {
                assertFalse(recipe.input().containsKey(supply));
                if (recipe.output().equals(inputs)) produced = true;
            }
            assertTrue(produced);
        }
        assertEquals(4, supplies.size());
    }

    @Test
    void consumerRequiresItsCompleteOperatingSupplies() {
        var structure = new StructureComponent(StructureType.RADAR, null, null);
        var entity = new Entity().add(structure);
        var primary = ResourceConsumerComponent.operatingInputs.get(StructureType.RADAR);
        var consumer = new ResourceConsumerComponent(entity, primary, TickClock.of(1),
                new StructureSystem(null, null, new GameEvents()));
        var inventory = structure.resources;
        inventory.put(ResourceType.METADATA, 5L);
        inventory.put(ResourceType.RAW_TRAFFIC, 100L);
        assertFalse(consumer.tryConsumeResources());
        assertEquals(5L, inventory.get(ResourceType.METADATA));
        inventory.put(ResourceType.RADAR_PULSE, 1L);
        assertTrue(consumer.tryConsumeResources());
        assertEquals(5L, inventory.get(ResourceType.METADATA));
        assertEquals(0L, inventory.get(ResourceType.RADAR_PULSE));
        assertEquals(100L, inventory.get(ResourceType.RAW_TRAFFIC));
    }

    @Test
    void allResourcesAreReachableFromDeposits() {
        var world = new WorldMapComponent();
        for (int seed = 0; seed < 25; seed++) {
            WorldGenerator.generateWorld(world, seed);
            var grid = world.navigation();
            for (var district : District.values()) {
                assertTrue(world.worldMap[district.x][district.y].canPlaceStructure());
                assertTrue(grid.reachable(grid.tile(64, 64), grid.tile(district.x, district.y)));
                var deposit = assertInstanceOf(WorldMapTile.OreDeposit.class, world.worldMap[district.x+3][district.y]);
                assertEquals(district.ore, deposit.oreType);
            }
            assertEquals(5, world.spawners.length);
            var available = EnumSet.noneOf(ResourceType.class);
            for (var column : world.worldMap)
                for (var tile : column)
                    if (tile instanceof WorldMapTile.OreDeposit ore) available.add(ore.oreType);
            int previous;
            do {
                previous = available.size();
                for (var recipe : ResourceConversion.values())
                    if (available.containsAll(recipe.input().keySet())) available.addAll(recipe.output().keySet());
            } while (available.size() != previous);
            assertTrue(available.containsAll(EnumSet.allOf(ResourceType.class)), "seed " + seed);
        }
    }
}
