package com.mixfa.freq_wars.internal.logic.wire.model;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.StructureType;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.NetworkStructure;
import com.mixfa.freq_wars.api.model.control.NetworkStructureLevel;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.PortsImpl;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Accessors(fluent = true)
public final class NetworkNodeImpl implements NetworkStructure {
    private final Entity entity;
    private final PortsImpl ports = new PortsImpl(this);
    private final NetworkPacketListener networkPacketListener;
    private final int x;
    private final int y;
    private final int id;
    private final List<NetworkStructData> data = new ArrayList<>();
    @Setter
    private int flags = 0;
    private final NetworkModel networkModel;

    public NetworkNodeImpl(
            Entity entity,
            NetworkPacketListener networkPacketListener,
            int x, int y, int id,
            NetworkModel networkModel) {
        this.entity = entity;
        this.networkPacketListener = networkPacketListener;
        this.x = x;
        this.y = y;
        this.id = id;
        this.networkModel = networkModel;
    }

    public NetworkNodeImpl(Entity entity, int id, NetworkPacketListener networkPacketListener, NetworkModel networkModel) {
        var posCmp = PositionComponent.mapper.get(entity);
        this(entity, networkPacketListener, posCmp.tilePosX(), posCmp.tilePosY(), id, networkModel);
    }

    @Override
    public String name() {
        return NameComponent.mapper.get(entity()).name;
    }

    public void send(
            NetworkNodeImpl target,
            NetworkPacket packet,
            long flags
    ) {
        assert ports.contains(target);
        networkModel.send(this, target, packet, flags);
    }

    public void receive(
            NetworkNodeImpl source,
            NetworkPacket packet,
            long flags
    ) {
        assert ports.contains(source);
        networkPacketListener.onPacketReceived(source, this, packet, flags);
    }

    public void checkWorking() {
        if (!isWorking())
            throw new GameException("Cannot process signal, strcture is broken");
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof NetworkNodeImpl that)) return false;

        return x == that.x && y == that.y && id == that.id && Objects.equals(entity, that.entity);
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(entity);
        result = 31 * result + x;
        result = 31 * result + y;
        result = 31 * result + id;
        return result;
    }

    @Override
    public boolean isCloudStorage() {
        return structureType() == StructureType.CLOUD_STORAGE;
    }

    @Override
    public boolean isWorking() {
        var healthCmp = HealthComponent.mapper.get(entity());
        return healthCmp == null || healthCmp.isWorking();
    }

    @Override
    public StructureType structureType() {
        return StructureComponent.mapper.get(entity()).type;
    }

    @Override
    public NetworkStructureLevel structureLevel() {
        return StructureComponent.mapper.get(entity()).level;
    }

    @Override
    public PortsImpl ports() {
        return ports;
    }

    public Entity entity() {
        return entity;
    }


    @Override
    public List<NetworkStructData> data() {
        return data;
    }

    @Override
    public String toString() {
        return "NetworkNodeImpl[" +
                "entity=" + entity + ", " +
                "ports=" + ports + ", " +
                "tokenReceiveListener=" + networkPacketListener + ", " +
                "x=" + x + ", " +
                "y=" + y + ", " +
                "id=" + id + ", " +
                "networkModel=" + networkModel + ']';
    }

}