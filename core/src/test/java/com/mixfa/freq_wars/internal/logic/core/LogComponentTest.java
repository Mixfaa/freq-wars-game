package com.mixfa.freq_wars.internal.logic.core;

import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.LogComponent;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import org.junit.jupiter.api.Test;

import static com.mixfa.freq_wars.api.enumeration.ResourceType.WIRE;
import static org.junit.jupiter.api.Assertions.*;

class LogComponentTest {
    @Test
    void retainsNewestFifteenPerEntity() {
        var factory = new EntityFactory();
        var log = LogComponent.mapper.get(factory.createEnemyEntity());
        for (int i = 0; i < 20; i++) log.add(new GameEvent.Produced(0, WIRE, i));
        assertEquals(15, log.entries().size());
        assertEquals(new GameEvent.Produced(0, WIRE, 19), log.entries().getFirst());
        assertEquals(new GameEvent.Produced(0, WIRE, 5), log.entries().getLast());
        assertTrue(LogComponent.mapper.get(factory.createPlayerEntity(0)).entries().isEmpty());
    }

    @Test
    void miningRecordsPartialAndFullOverflow() {
        var inventory = new StructureSystem(null, new TokenTable(), new GameEvents());
        var miner = new EntityFactory().createPlayerEntity(0);
        miner.add(PositionComponent.entity(0, 0));
        var control = new StructureControlImpl(miner, null, inventory);
        var stock = new StructureComponent(StructureType.MINER, control, null);
        miner.add(stock);
        stock.inventoryLimit = 5;
        inventory.sendOrThrow(WIRE, 5, miner);
        var id = Flags.extractId(miner.flags);
        var log = LogComponent.mapper.get(miner);
        assertEquals(java.util.List.of(new GameEvent.Produced(id, WIRE, 5)), log.entries());
        inventory.sendOrThrow(WIRE, 3, miner);
        assertEquals(new GameEvent.Burned(WIRE, 3, miner), log.entries().getFirst());
        stock.inventoryLimit = 7;
        inventory.sendOrThrow(WIRE, 6, miner);
        assertEquals(new GameEvent.Burned(WIRE, 4, miner), log.entries().getFirst());
        assertEquals(new GameEvent.Produced(id, WIRE, 6), log.entries().get(1));
        assertEquals(7L, stock.resources.get(WIRE));
    }
}
