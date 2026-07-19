package com.mixfa.freq_wars.internal.logic.wire.model;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.StructureType;
import com.mixfa.freq_wars.api.model.control.NetworkStructure;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.resource.ResourceTokenImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.*;

@Getter
@Accessors(fluent = true)
public final class NetworkNodeImpl implements NetworkStructure {
    private final Entity entity;
    private final Set<NetworkNodeImpl> connections;
    private final TokenReceiveListener tokenReceiveListener;
    private final int x;
    private final int y;
    private final int id;
    private final List<NetworkStructData> data = new ArrayList<>();
    @Setter
    private int flags = 0;
    private final NetworkModel networkModel;

    public NetworkNodeImpl(
            Entity entity,
            Set<NetworkNodeImpl> connections,
            TokenReceiveListener tokenReceiveListener,
            int x, int y, int id,
            NetworkModel networkModel) {
        this.entity = entity;
        this.connections = connections;
        this.tokenReceiveListener = tokenReceiveListener;
        this.x = x;
        this.y = y;
        this.id = id;
        this.networkModel = networkModel;
    }

    public NetworkNodeImpl(Entity entity, int id, TokenReceiveListener tokenReceiveListener, NetworkModel networkModel) {
        var posCmp = PositionComponent.mapper.get(entity);
        this(entity, new HashSet<>(), tokenReceiveListener, posCmp.tilePosX(), posCmp.tilePosY(), id, networkModel);
    }

    @Override
    public String name() {
        return NameComponent.mapper.get(entity()).name;
    }

    public void send(
            NetworkNodeImpl target,
            ResourceTokenImpl token,
            long flags
    ) {
        assert connections.contains(target);
        networkModel.send(this, target, token, flags);
    }

    public void receive(
            NetworkNodeImpl source,
            ResourceTokenImpl token,
            long flags
    ) {
        assert connections.contains(source);
        tokenReceiveListener.onTokenReceived(source, this, token, flags);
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

    public Entity entity() {
        return entity;
    }

    @Override
    public Set<NetworkNodeImpl> connections() {
        return connections;
    }

    @Override
    public List<NetworkStructData> data() {
        return data;
    }

    @Override
    public String toString() {
        return "NetworkNodeImpl[" +
                "entity=" + entity + ", " +
                "connections=" + connections + ", " +
                "tokenReceiveListener=" + tokenReceiveListener + ", " +
                "x=" + x + ", " +
                "y=" + y + ", " +
                "id=" + id + ", " +
                "networkModel=" + networkModel + ']';
    }

}