package com.mixfa.freq_wars.internal.logic.objectives;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.logic.industry.PowerSystem;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

public final class ObjectiveWorld {
    private final ImmutableArray<Entity> nodes;
    private final CloudStorageSystem storage;
    private final PowerSystem power;
    public final ResearchSystem research;

    public ObjectiveWorld(Engine engine) {
        nodes = engine.getEntitiesFor(Family.all(StructureComponent.class).get());
        storage = engine.getSystem(CloudStorageSystem.class);
        power = engine.getSystem(PowerSystem.class);
        research = engine.getSystem(ResearchSystem.class);
    }

    public long stock(ResourceType type) { return storage.resourcesUnsafe().getOrDefault(type, 0L); }

    public Entity find(StructureType type, boolean connected) {
        var grid = power.grid(storage.getCloudStorageEntity());
        for (var node : nodes)
            if (StructureComponent.mapper.get(node).type == type && (!connected || grid != null && grid == power.grid(node)))
                return node;
        return null;
    }

    private boolean mines(Entity node, ResourceType resource) {
        var miner = MinerComponent.mapper.get(node);
        if (miner == null) return false;
        for (var deposit : miner.deposits) if (deposit.type() == resource) return true;
        return false;
    }

    public Entity miner(ResourceType resource) {
        for (var node : nodes) if (mines(node, resource)) return node;
        return null;
    }

    public Entity line(ResourceType input, StructureType machine) {
        var core = storage.getCloudStorageEntity();
        for (var node : nodes) {
            var structure = StructureComponent.mapper.get(node);
            if (structure.type != machine) continue;
            var ports = structure.structControl.ports().getPorts();
            if (!ports.contains(core)) continue;
            for (var source : ports) if (mines(source, input)) return node;
        }
        return null;
    }
}
