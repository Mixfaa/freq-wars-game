package com.mixfa.freq_wars.internal.logic.core.impl;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.control.PortDirection;
import com.mixfa.freq_wars.api.control.PortView;
import com.mixfa.freq_wars.api.control.Ports;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.utils.IterableMapper;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class PortsImpl implements Ports<StructureControlImpl> {
    public static final int MAX_PORTS = 20;

    private final List<Entity> outputs = new ArrayList<>();
    private final List<Entity> inputs = new ArrayList<>();
    private final List<Entity> all = new ArrayList<>();

    private transient final EntityPortView outputsView = new EntityPortView(outputs);
    private transient final EntityPortView inputsView = new EntityPortView(inputs);
    private transient final EntityPortView allView = new EntityPortView(all);

    public PortsImpl() {
    }

    @Override
    public PortView<StructureControlImpl> outputs() {
        return outputsView;
    }

    @Override
    public PortView<StructureControlImpl> inputs() {
        return inputsView;
    }

    @Override
    public PortView<StructureControlImpl> all() {
        return allView;
    }

    @Override
    public PortDirection directionOf(StructureControlImpl node) {
        return directionOfEntity(node.entity());
    }

    public PortDirection directionOfEntity(Entity entity) {
        boolean out = containsRef(outputs, entity);
        boolean in = containsRef(inputs, entity);
        if (out && in) return PortDirection.BOTH;
        if (out) return PortDirection.OUT;
        if (in) return PortDirection.IN;
        return null;
    }

    @Override
    public boolean hasFreePorts() {
        return all.size() < MAX_PORTS;
    }

    public boolean canConnect(StructureControlImpl node) {
        return hasFreePorts() || containsRef(all, node.entity());
    }

    @Override
    public int maxPorts() {
        return MAX_PORTS;
    }

    public List<Entity> getOutputEntities() {
        return Collections.unmodifiableList(outputs);
    }

    public List<Entity> getInputEntities() {
        return Collections.unmodifiableList(inputs);
    }

    public List<Entity> getAllEntities() {
        return Collections.unmodifiableList(all);
    }

    public void connect(StructureControlImpl node, PortDirection direction) {
        connectEntity(node.entity(), direction);
    }

    public void connectEntity(Entity entity, PortDirection direction) {
        boolean alreadyPeer = containsRef(all, entity);
        if (!alreadyPeer && !hasFreePorts())
            throw new GameException("No free ports");

        boolean addOut = direction.canSend() && !containsRef(outputs, entity);
        boolean addIn = direction.canReceive() && !containsRef(inputs, entity);
        if (!addOut && !addIn)
            throw new GameException("Duplicate port");

        if (addOut) outputs.add(entity);
        if (addIn) inputs.add(entity);
        if (!alreadyPeer) all.add(entity);
    }

    public boolean disconnect(StructureControlImpl node, PortDirection direction) {
        Entity entity = node.entity();
        boolean changed = false;
        if (direction.canSend()) changed |= removeRef(outputs, entity);
        if (direction.canReceive()) changed |= removeRef(inputs, entity);
        if (changed && !containsRef(outputs, entity) && !containsRef(inputs, entity)) {
            removeRef(all, entity);
        }
        return changed;
    }

    public void replaceEntity(Entity oldEntity, Entity newEntity) {
        replaceRef(outputs, oldEntity, newEntity);
        replaceRef(inputs, oldEntity, newEntity);
        replaceRef(all, oldEntity, newEntity);
    }

    private static boolean containsRef(List<Entity> list, Entity target) {
        for (int i = 0; i < list.size(); i++)
            if (list.get(i) == target) return true;
        return false;
    }

    private static boolean removeRef(List<Entity> list, Entity target) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == target) {
                list.remove(i);
                return true;
            }
        }
        return false;
    }

    private static void replaceRef(List<Entity> list, Entity oldEntity, Entity newEntity) {
        for (int i = 0; i < list.size(); i++)
            if (list.get(i) == oldEntity) list.set(i, newEntity);
    }

    private static final class EntityPortView implements PortView<StructureControlImpl> {
        private final List<Entity> entities;
        private final IterableMapper<Entity, StructureControlImpl> mapper;

        private EntityPortView(List<Entity> entities) {
            this.entities = entities;
            this.mapper = new IterableMapper<>(
                    entities::iterator,
                    ent -> StructureComponent.mapper.get(ent).structControl
            );
        }

        @Override
        public int size() {
            return entities.size();
        }

        @Override
        public boolean isEmpty() {
            return entities.isEmpty();
        }

        @Override
        public boolean contains(StructureControlImpl node) {
            return containsRef(entities, node.entity());
        }

        @Override
        public StructureControlImpl get(int index) {
            return StructureComponent.mapper.get(entities.get(index)).structControl;
        }

        @Override
        public StructureControlImpl findById(int id) {
            for (int i = 0; i < entities.size(); i++) {
                Entity port = entities.get(i);
                if (Flags.extractId(port.flags) == id)
                    return StructureComponent.mapper.get(port).structControl;
            }
            return null;
        }

        @NotNull
        @Override
        public Iterator<StructureControlImpl> iterator() {
            return mapper.iterator();
        }
    }
}
