package com.mixfa.freq_wars.api.model.impls;

import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.Splitter;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.api.model.annotation.RegisterStructureCreator;
import com.mixfa.freq_wars.api.model.control.*;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;

public final class DefaultImpl {
    private DefaultImpl() {
    }

    private static class CircularRouterImpl implements Structure, PacketReceivedListener {
        public CircularRouterImpl(StructController inv) {
            inv.subscribeReceive(this);
        }

        private int prevConnectionId = 0;

        @Override
        public void onResourceReceived(StructController structController, NetworkPacket packet, NetworkStructure source, long flags) {
            if (!(packet instanceof ResourceToken token))
                return;
            var connections = structController.getStructure().ports();

            if (prevConnectionId == connections.size()) {
                prevConnectionId = 0;
            }

            int i = 0;
            for (NetworkStructure connection : connections) {
                if (i == prevConnectionId) {
                    if (source == connection) {
                        structController.release(token);
                        return;
                    }
                    structController.send(token, connection, flags);
                    ++prevConnectionId;
                    return;
                }
                ++i;
            }
            structController.release(token);

        }
    }

    private static class CloudStorageRouter implements Structure, PacketReceivedListener {
        public CloudStorageRouter(StructController inv) {
            inv.subscribeReceive(this);
        }

        @Override
        public void onResourceReceived(StructController structController, NetworkPacket packet, NetworkStructure source, long flags) {
            if (!(packet instanceof ResourceToken token))
                return;

            var connections = structController.getStructure().ports();
            for (NetworkStructure connection : connections) {
                if (connection.isCloudStorage()) {
                    structController.send(token, connection, flags);
                    return;
                }
            }

            structController.release(token);
        }
    }

    private static class SplitterRouter implements Structure, PacketReceivedListener {
        public SplitterRouter(StructController struct) {
            struct.subscribeReceive(this);
        }

        @Override
        public void onResourceReceived(StructController structController, NetworkPacket packet, NetworkStructure source, long flags) {
            if (!(packet instanceof ResourceToken token))
                return;

            var connections = structController.getStructure().ports();
            var tokens = Splitter.splitEven(token, connections.size() - 1);

            int tokenIndex = 0;
            for (NetworkStructure connection : connections) {
                if (connection == source)
                    continue;

                structController.send(tokens.get(tokenIndex), connection, flags);
                ++tokenIndex;
            }
        }
    }

    private static class OnDemandRouter implements Structure, PacketReceivedListener {
        public OnDemandRouter(StructController struct) {
            struct.subscribeReceive(this);
        }

        @Override
        public void onResourceReceived(StructController structController, NetworkPacket packet, NetworkStructure source, long flags) {
            if (!(packet instanceof ResourceToken token))
                return;

            var type = token.resourceType();

            var connections = structController.getStructure().ports();

            for (NetworkStructure connection : connections) {
                if (connection == source) continue;

                var consumerData = connection.findFistDataOfClass(NetworkStructData.ResourceConsumerData.class);
                if (consumerData == null || !consumerData.getResourceTypes().contains(type)) continue;

                structController.send(token, connection, flags);
                return;
            }

            structController.release(token);
        }
    }

    private static class CircularJammerRouter extends CircularRouterImpl {
        public CircularJammerRouter(StructController inv, JammerControlUnit jammerControlUnit) {
            super(inv);
        }
    }

    @RegisterStructureCreator(name = "Splitter")
    public static StructureCreators.SimpleStructure<?> splitterRouter() {
        return SplitterRouter::new;
    }

    @RegisterStructureCreator(name = "On demand router")
    public static StructureCreators.SimpleStructure<?> onDemandRouter() {
        return OnDemandRouter::new;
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