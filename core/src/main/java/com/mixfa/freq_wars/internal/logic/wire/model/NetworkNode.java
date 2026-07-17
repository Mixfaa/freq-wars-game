package com.mixfa.freq_wars.internal.logic.wire.model;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.apache.commons.lang3.function.TriConsumer;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.StructureType;
import com.mixfa.freq_wars.api.model.control.DataHolder;
import com.mixfa.freq_wars.api.model.control.NetworkStructure;
import com.mixfa.freq_wars.api.model.control.Router;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

public sealed interface NetworkNode extends NetworkStructure {
    Entity entity();

    Set<NetworkNode> connections();

    void receiveSignal(NetworkNode source, List<NetworkNode> table, ResourceType type, long amount, DataHolder data);

    @Override
    default String name() {
        return NameComponent.mapper.get(entity()).name;
    }

    int x();

    int y();

    int id();

    default void checkWorking() {
        if (!isWorking())
            throw new GameException("Cannot process signal, strcutre is broken");
    }

    @Override
    default boolean isWorking() {
        var healthCmp = HealthComponent.mapper.get(entity());
        return healthCmp == null ? true : healthCmp.isWorking();
    }

    @Override
    default StructureType structureType() {
        return StructureComponent.mapper.get(entity()).type;
    }

    record SourceNode(Entity entity, Router router, Set<NetworkNode> connections, int x, int y, int id)
            implements NetworkNode {
        public SourceNode(Entity entity, Router router, int id) {
            var posCmp = PositionComponent.mapper.get(entity);
            this(entity, router, new HashSet<>(), posCmp.tilePosX(), posCmp.tilePosY(), id);
        }

        public void emitSignal(List<NetworkNode> table, ResourceType type, long amount, long flags) {
            checkWorking();
            var dh = new DataHolder(flags);
            var target = router.route(this, this, this.connections, table, type, amount, dh);
            target.receiveSignal(this, table, type, amount, dh);
        }

        @Override
        public void receiveSignal(NetworkNode source, List<NetworkNode> table, ResourceType type, long amount,
                DataHolder data) {
            throw new GameException("Unimplemented");
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof

            SourceNode(Entity entity1, Router router1, Set<NetworkNode> connections1, int x1, int y1, int id1)))
                return false;

            return x == x1 && y == y1 && id == id1 && Objects.equals(entity, entity1) && Objects.equals(router, router1)
                    && Objects.equals(connections, connections1);
        }

        @Override
        public int hashCode() {
            int result = Objects.hashCode(entity);
            result = 31 * result + Objects.hashCode(router);
            result = 31 * result + x;
            result = 31 * result + y;
            result = 31 * result + id;
            return result;
        }
    }

    record RoutingNode(Entity entity, Router router, Set<NetworkNode> connections, int x, int y, int id)
            implements NetworkNode {
        public RoutingNode(Entity entity, Router router, int id) {
            var posCmp = PositionComponent.mapper.get(entity);
            this(entity, router, new HashSet<>(), posCmp.tilePosX(), posCmp.tilePosY(), id);
        }

        @Override
        public void receiveSignal(NetworkNode source, List<NetworkNode> table, ResourceType type, long amount,
                DataHolder data) {
            checkWorking();
            var target = router.route(this, source, this.connections, table, type, amount, data);
            if (target == null || !connections.contains(target))
                throw new GameException("!");

            target.receiveSignal(this, table, type, amount, data);
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof

            RoutingNode(Entity entity1, Router router1, Set<NetworkNode> connections1, int x1, int y1, int id1)))
                return false;

            return x == x1 && y == y1 && id == id1 && Objects.equals(entity, entity1) && Objects.equals(router, router1)
                    && Objects.equals(connections, connections1);
        }

        @Override
        public int hashCode() {
            int result = Objects.hashCode(entity);
            result = 31 * result + Objects.hashCode(router);
            result = 31 * result + x;
            result = 31 * result + y;
            result = 31 * result + id;
            return result;
        }
    }

    record TerminatingNode(Entity entity, TriConsumer<Entity, ResourceType, Long> onReceiveSignal,
            Set<NetworkNode> connections, int x, int y, int id) implements NetworkNode {
        public TerminatingNode(Entity entity, TriConsumer<Entity, ResourceType, Long> onReceiveSignal, int id) {
            var posCmp = PositionComponent.mapper.get(entity);
            this(entity, onReceiveSignal, new HashSet<>(), posCmp.tilePosX(), posCmp.tilePosY(), id);
        }

        @Override
        public boolean isCloudStorage() {
            return Flags.hasFlag(entity.flags, Flags.CLOUD_STORAGE);
        }

        @Override
        public void receiveSignal(NetworkNode source, List<NetworkNode> table, ResourceType type, long amount,
                DataHolder data) {
            checkWorking();
            onReceiveSignal.accept(entity, type, amount);
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof

            TerminatingNode(Entity entity1, TriConsumer<Entity, ResourceType, Long> receiveSignal, Set<NetworkNode> connections1, int x1, int y1, int id1)))
                return false;

            return x == x1 && y == y1 && id == id1 && Objects.equals(entity, entity1)
                    && Objects.equals(connections, connections1) && Objects.equals(onReceiveSignal, receiveSignal);
        }

        @Override
        public int hashCode() {
            int result = Objects.hashCode(entity);
            result = 31 * result + Objects.hashCode(onReceiveSignal);
            result = 31 * result + x;
            result = 31 * result + y;
            result = 31 * result + id;
            return result;
        }
    }
}
