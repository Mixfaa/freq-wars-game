package com.mixfa.freq_wars.internal.logic.radar;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.control.radar.RadarEvent;
import com.mixfa.freq_wars.api.control.radar.RadarTarget;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitComponent;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.enemy.component.EnemyComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.radar.component.RadarComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RadarSystemTest {
    @Test
    void scansInFamilyOrderAndRefreshesPositionsOnNextScan() {
        var engine = new Engine();
        var network = new NetworkModel(new TokenTable(), new GameEvents());
        engine.addSystem(new RadarSystem(network, new WorldSpatialIndex(engine)));
        var scans = new ArrayList<List<Float>>();
        var radar = new Entity().add(new ControlUnitComponent()).add(PositionComponent.entity(0, 0));
        var control = new StructureControlImpl(radar, network, null);
        control.addPacketHandler((_, packet, _, _) -> {
            var event = (RadarEvent.TargetsEvent) packet;
            scans.add(event.targets.stream().map(RadarTarget::distance).toList());
            return PacketReceivedResult.PROCESSED;
        });
        var power = ResourceConsumerComponent.withDefault2SecTimer(radar, Map.of(), null);
        power.isWorking = true;
        radar.add(new RadarComponent(radar)).add(power)
                .add(new StructureComponent(StructureType.RADAR, control, null));
        engine.addEntity(radar);
        var far = target(engine, RadarComponent.RADAR_RADIUS);
        target(engine, 10);
        var unarmed = new Entity().add(PositionComponent.entity(5, 0))
                .add(new EnemyComponent(null, null)).add(new HealthComponent(100, 100));
        unarmed.flags = Flags.ENEMY_ENTITY;
        engine.addEntity(unarmed);
        for (int i = 0; i < 64; i++) target(engine, 2000 + i);

        for (int i = 0; i < 29; i++) engine.update(1f / 60);
        assertTrue(scans.isEmpty());
        engine.update(1f / 60);
        assertEquals(List.of(RadarComponent.RADAR_RADIUS, 10f), scans.getFirst());
        far.x += 1;
        for (int i = 0; i < 30; i++) engine.update(1f / 60);
        assertEquals(2, scans.size());
        assertEquals(List.of(10f), scans.getLast());
    }

    private PositionComponent target(Engine engine, float x) {
        var position = PositionComponent.entity(x, 0);
        var target = new Entity().add(position).add(new EnemyComponent(null, null))
                .add(new HealthComponent(100, 100)).add(new DamageComponent(1, 1, null, null));
        target.flags = Flags.ENEMY_ENTITY;
        engine.addEntity(target);
        return position;
    }
}
