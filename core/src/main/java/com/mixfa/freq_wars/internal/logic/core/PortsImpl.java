package com.mixfa.freq_wars.internal.logic.core;

import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.Ports;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Iterator;

@RequiredArgsConstructor
public class PortsImpl implements Ports<StructureControlImpl> {
    private final int thisNodeId;
    private final int[] ports = new int[10];

    {
        Arrays.fill(ports, -1);
    }

    @Override
    public int size() {
        int size = 0;
        for (var port : ports)
            if (port != -1)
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

    private static void addPort(int[] ports, int nodeId) {
        for (int i = 0; i < ports.length; i++) {
            var p = ports[i];
            if (p == -1) {
                ports[i] = nodeId;
                return;
            }
        }
    }

    private static void removeNode(int[] ports, int nodeId) {
        if (nodeId == -1) return;

        for (int i = 0; i < ports.length; i++) {
            var p = ports[i];
            if (p == nodeId)
                ports[i] = -1;
        }
    }


    @Override
    public void connect(StructureControlImpl node) {
        if (!hasFreePorts() || !node.ports().hasFreePorts())
            throw new GameException("No free ports");

        addPort(ports, node.id());
        addPort(node.ports().ports, thisNodeId);
    }

    @Override
    public void disconnect(StructureControlImpl node) {
        removeNode(ports, node.id());
        removeNode(node.ports().ports, thisNodeId);
    }

    @Override
    public boolean contains(StructureControlImpl node) {
        for (var port : ports) {
            if (port == node.id())
                return true;
        }
        return false;
    }

    @Override
    public StructureControlImpl get(int index) {
        return StructureComponent.mapper.get(
                EntityLookup.instance.get(ports[index])
        ).structControl;
    }

    @NotNull
    @Override
    public Iterator<StructureControlImpl> iterator() {
        return new Iterator<>() {
            private int index = 0;

            @Override
            public boolean hasNext() {
                while (index < ports.length && ports[index] != -1)
                    index++;
                return index < ports.length;
            }

            @Override
            public StructureControlImpl next() {
                if (!hasNext())
                    throw new java.util.NoSuchElementException();
                return StructureComponent.mapper.get(
                        EntityLookup.instance.get(ports[index++])
                ).structControl;
            }
        };
    }
}