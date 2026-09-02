package com.mixfa.freq_wars.internal.logic.core.impl;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.Ports;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

@RequiredArgsConstructor
public class PortsImpl implements Ports<StructureControlImpl> {
    @Getter
    private final List<Entity> ports = new ArrayList<>();
    private static final int MAX_PORTS = 10;

    public PortsImpl(Entity[] ports) {
        this.ports.addAll(Arrays.asList(ports));
    }

    @Override
    public int size() {
        return ports.size();
    }

    @Override
    public boolean isEmpty() {
        return ports.isEmpty();
    }

    @Override
    public boolean hasFreePorts() {
        return size() < MAX_PORTS;
    }

    @Override
    public void connect(StructureControlImpl node) {
        if (!hasFreePorts())
            throw new GameException("No free ports");
        if (contains(node))
            throw new GameException("Duplicate port");

        ports.add(node.entity());
    }

    @Override
    public void disconnect(StructureControlImpl node) {
        ports.removeIf(entity -> entity == node.entity());
    }

    @Override
    public boolean contains(StructureControlImpl node) {
        for (var port : ports) {
            if (port == node.entity)
                return true;
        }
        return false;
    }

    @Override
    public StructureControlImpl get(int index) {
        return StructureComponent.mapper.get(ports.get(index)).structControl;
    }

    @Override
    public StructureControlImpl findById(int id) {
        for (Entity port : ports)
            if (Flags.extractId(port.flags) == id)
                return StructureComponent.mapper.get(port).structControl;

        return null;
    }

    @NotNull
    @Override
    public Iterator<StructureControlImpl> iterator() {
        return new Iterator<>() {
            private final Iterator<Entity> iterator = ports.iterator();

            @Override
            public boolean hasNext() {
                return iterator.hasNext();
            }

            @Override
            public StructureControlImpl next() {
                return StructureComponent.mapper.get(iterator.next()).structControl;
            }
        };
    }
}