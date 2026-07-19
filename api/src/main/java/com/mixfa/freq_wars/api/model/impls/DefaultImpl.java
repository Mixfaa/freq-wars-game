package com.mixfa.freq_wars.api.model.impls;

import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.api.model.annotation.RegisterStructureCreator;
import com.mixfa.freq_wars.api.model.control.Inventory;
import com.mixfa.freq_wars.api.model.control.JammerControlUnit;
import com.mixfa.freq_wars.api.model.control.NetworkStructure;
import com.mixfa.freq_wars.api.model.control.ResourceTokenReceivedListener;

public final class DefaultImpl {
    private DefaultImpl() {
    }

    private static class CircularRouterImpl implements Structure, ResourceTokenReceivedListener {
        public CircularRouterImpl(Inventory inv) {
            inv.subscribeReceive(this);
        }

        private int prevConnectionId = 0;

        @Override
        public void onResourceReceived(Inventory inventory, ResourceToken token, NetworkStructure source, long flags) {
            var connections = inventory.getStructure().connections();

            if (prevConnectionId == connections.size()) {
                prevConnectionId = 0;
            }

            int i = 0;
            for (NetworkStructure connection : connections) {
                if (i == prevConnectionId) {
                    if (source == connection) {
                        inventory.release(token);
                        return;
                    }
                    inventory.send(token, connection, flags);
                    ++prevConnectionId;
                    return;
                }
                ++i;
            }
            inventory.release(token);

        }
    }

    private static class CloudStorageRouter implements Structure, ResourceTokenReceivedListener {
        public CloudStorageRouter(Inventory inv) {
            inv.subscribeReceive(this);
        }

        @Override
        public void onResourceReceived(Inventory inventory, ResourceToken token, NetworkStructure source, long flags) {
            var connections = inventory.getStructure().connections();
            for (NetworkStructure connection : connections) {
                if (connection.isCloudStorage()) {
                    inventory.send(token, connection, flags);
                    return;
                }
            }

            inventory.release(token);
        }
    }

    private static class CircularJammerRouter extends CircularRouterImpl {
        public CircularJammerRouter(Inventory inv, JammerControlUnit jammerControlUnit) {
            super(inv);
        }
    }

    @RegisterStructureCreator(name = "Circular router")
    public static StructureCreators.SimpleStructure<?> circularRouter() {
        return CircularRouterImpl::new;
    }

    @RegisterStructureCreator(name = "Cloud Storage router")
    public static StructureCreators.SimpleStructure<?> cloudStorageRouter() {
        return CloudStorageRouter::new;
    }

    @RegisterStructureCreator(name = "Circular jammer-router")
    public static StructureCreators.Jammer<?> circularJammerRouter() {
        return CircularJammerRouter::new;
    }
}