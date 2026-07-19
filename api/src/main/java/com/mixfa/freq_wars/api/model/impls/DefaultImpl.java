package com.mixfa.freq_wars.api.model.impls;

import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.api.model.annotation.RegisterStructureCreator;
import com.mixfa.freq_wars.api.model.control.*;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class DefaultImpl {
    private DefaultImpl() {
    }

    private static class CircularRouterImpl implements Structure, PacketReceivedListener {
        public CircularRouterImpl(StructureControl inv) {
            inv.subscribeReceive(this);
        }

        private int prevConnectionId = 0;

        @Override
        public void onPacketReceived(StructureControl structureControl, NetworkPacket packet, NetworkStructure source, long flags) {
            if (!(packet instanceof ResourceToken token))
                return;
            var connections = structureControl.getStructure().ports();

            if (prevConnectionId == connections.size()) {
                prevConnectionId = 0;
            }

            int i = 0;
            for (NetworkStructure connection : connections) {
                if (i == prevConnectionId) {
                    if (source == connection) {
                        structureControl.putToken(token);
                        return;
                    }
                    structureControl.send(token, connection, flags);
                    ++prevConnectionId;
                    return;
                }
                ++i;
            }
            structureControl.putToken(token);

        }
    }

    private static class CloudStorageRouter implements Structure, PacketReceivedListener {
        public CloudStorageRouter(StructureControl inv) {
            inv.subscribeReceive(this);
        }

        @Override
        public void onPacketReceived(StructureControl structureControl, NetworkPacket packet, NetworkStructure source, long flags) {
            if (!(packet instanceof ResourceToken token))
                return;
            var connections = structureControl.getStructure().ports();
            for (NetworkStructure connection : connections) {
                if (connection.isCloudStorage()) {
                    structureControl.send(token, connection, flags);
                    return;
                }
            }

            structureControl.putToken(token);
        }
    }


    private static class CircularJammerRouter extends CircularRouterImpl {
        public CircularJammerRouter(StructureControl inv, JammerControlUnit jammerControlUnit) {
            super(inv);
        }
    }

    private static class OnDemandRouter implements Structure, PacketReceivedListener {
        private final NetworkStructData.ConnectionSelectData enabledOutputs = new NetworkStructData.ConnectionSelectData("Enabled outputs");
        private final Set<NetworkStructure> history = new HashSet<>();

        public OnDemandRouter(StructureControl struct) {
            struct.subscribeReceive(this);
            struct.getStructure().data().add(enabledOutputs);
        }

        @Override
        public void onPacketReceived(StructureControl struct, NetworkPacket packet, NetworkStructure source, long flags) {
            if (!(packet instanceof ResourceToken token))
                return;

            var ports = struct.getStructure().ports();
            var receivedTokenType = token.resourceType();

            for (int i = 0; i < 2; i++) { // try one more time if not sent
                for (NetworkStructure port : ports) {
                    if (!enabledOutputs.getSelectedConnections().contains(port))
                        continue;

                    var consumerData = port.findFistDataOfClass(NetworkStructData.ResourceConsumerData.class);
                    if (consumerData == null || !consumerData.getResourceTypes().contains(receivedTokenType)) continue;

                    if (history.contains(port)) continue;

                    struct.send(token, port, flags);
                    history.add(port);
                    return;
                }

                history.clear();
            }

            struct.putToken(token);
        }
    }

//    private static class CompositeRouter implements Structure, PacketReceivedListener {
//        private final List<PacketReceivedListener> routers = new ArrayList<>();
//        public CompositeRouter(StructureControl struct) {
//            struct.subscribeReceive(this);
//        }
//
//        @Override
//        public void onPacketReceived(StructureControl structureControl, NetworkPacket packet, NetworkStructure source, long flags) {
//
//        }
//    }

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