package com.mixfa.freq_wars.api.model.impls;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.api.model.control.DataHolder;
import com.mixfa.freq_wars.api.model.control.Inventory;
import com.mixfa.freq_wars.api.model.control.NetworkStructure;
import com.mixfa.freq_wars.api.model.control.Router;

public final class DefaultImpl {
    private DefaultImpl() {
    }

    private static final class MinerSendingToNearestTransmitterImpl implements Structure {
        public MinerSendingToNearestTransmitterImpl(Inventory inventory) {
            inventory.subscribeOnResourceAdded((inv, type, amount) -> {
                inv.sendToNearestTransmitter(type, amount, 0);
            });
        }
    }

    private static final class CircutRouterImpl implements Router {
        private int counter = 0;

        @Override
        public <T extends NetworkStructure> T route(T thizz, T signalSource, Set<T> connections, List<T> table,
                ResourceType type, long amount, DataHolder data) {
            int i = 0;

            if (connections.size() >= counter)
                counter = 0;

            for (var connection : connections) {
                if (connection == signalSource)
                    continue;

                if (i == counter) {
                    ++counter;
                    return connection;
                }

                ++i;
            }

            return signalSource;
        }
    }

    private static final class CloudStorageOrFirstRouter implements Router {

        @Override
        public <T extends NetworkStructure> T route(T thizz, T signalSource, Set<T> connections, List<T> table,
                ResourceType type, long amount, DataHolder data) {
            for (T con : connections) {
                if (con.isCloudStorage())
                    return con;

            }

            for (T con : connections)
                return con;

            throw new GameException("Cloud storage not found");
        }

    }

    public static StructureCreators.Miner<Structure> minerSendingToNearestTransmitter() {
        return MinerSendingToNearestTransmitterImpl::new;
    }

    public static Supplier<Router> cloudStorageRouter() {
        return CloudStorageOrFirstRouter::new;
    }

    public static Supplier<Router> circuitRouter() {
        return CircutRouterImpl::new;
    }
}
