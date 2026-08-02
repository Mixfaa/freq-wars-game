package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.Ports;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;

@RequiredArgsConstructor
public class PortsImpl implements Ports<StructureControlImpl> {
    @Getter
    private final Entity[] ports = new Entity[10];

    public PortsImpl(Entity[] ports) {
        System.arraycopy(ports, 0, this.ports, 0, this.ports.length);
    }

    @Override
    public int size() {
        int size = 0;
        for (var port : ports)
            if (port != null)
                ++size;
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean hasFreePorts() {
        return size() < ports.length;
    }

    private static void addPort(Entity[] ports, Entity node) {
        for (int i = 0; i < ports.length; i++) {
            var p = ports[i];
            if (p == null) {
                ports[i] = node;
                return;
            }
        }
    }

    private static void removeNode(Entity[] ports, Entity node) {
        if (node == null) return;

        for (int i = 0; i < ports.length; i++) {
            var p = ports[i];
            if (p == node)
                ports[i] = null;
        }
    }


    @Override
    public void connect(StructureControlImpl node) {
        if (!hasFreePorts() || !node.ports().hasFreePorts())
            throw new GameException("No free ports");

        addPort(ports, node.entity);
    }

    @Override
    public void disconnect(StructureControlImpl node) {
        removeNode(ports, node.entity);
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
        return StructureComponent.mapper.get(ports[index]).structControl;
    }

    @NotNull
    @Override
    public Iterator<StructureControlImpl> iterator() {
        return new Iterator<>() {

            private int index = 0;

            @Override
            public boolean hasNext() {
                while (index < ports.length && ports[index] == null) {
                    index++;
                }
                return index < ports.length;
            }

            @Override
            public StructureControlImpl next() {
                if (!hasNext()) {
                    throw new java.util.NoSuchElementException();
                }
                return StructureComponent.mapper.get(ports[index++]).structControl;
            }
        };
    }
}