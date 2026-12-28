package com.mixfa.freq_wars.internal.logic.serialization;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

import java.util.LinkedHashMap;

public final class SerializationSupport {

    private Engine engine;

    public void init(Engine engine) {
        this.engine = engine;
    }

    public <T extends EntitySystem> T getSystem(Class<T> systemType) {
        return engine.getSystem(systemType);
    }

    private final LinkedHashMap<Integer, Entity> entities = new LinkedHashMap<>();

    void addEntity(Entity entity) {
        int id = Flags.extractId(entity.flags);
        if (entities.putIfAbsent(id, entity) != null)
            throw new IllegalArgumentException("Duplicate entity ID " + id);
    }

    // The core is rebuilt on load. Zero is reserved for its ports, outside the entity ID range.
    private final Entity coreReference = new Entity();

    public Entity resolvePort(int id) {
        return id == 0 ? coreReference : findById(id);
    }

    void addEntitiesToEngine(CloudStorageSystem storage) {
        for (var entity : entities.values()) {
            var structure = StructureComponent.mapper.get(entity);
            if (structure == null) continue;
            var ports = structure.structControl.ports();
            var coreDirection = ports.directionOfEntity(coreReference);
            if (coreDirection == null) continue;
            var core = storage.getCloudStorageEntity();
            ports.replaceEntity(coreReference, core);
            StructureComponent.mapper.get(core).structControl.ports()
                    .connect(structure.structControl, coreDirection.reverse());
        }
        entities.values().forEach(engine::addEntity);
    }

    void clearPendingEntities() {
        entities.clear();
    }

    public Entity findById(int id) {
        var entity = entities.get(id);
        if (entity == null)
            throw new IllegalArgumentException("Unknown entity ID " + id);
        return entity;
    }
}
