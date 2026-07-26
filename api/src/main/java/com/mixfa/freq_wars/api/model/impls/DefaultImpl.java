package com.mixfa.freq_wars.api.model.impls;

import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.api.model.annotation.PacketHandlerCreator;
import com.mixfa.freq_wars.api.model.annotation.RegisterPacketHandler;
import com.mixfa.freq_wars.api.model.annotation.RegisterStructureCreator;
import com.mixfa.freq_wars.api.model.control.*;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;

import java.util.HashSet;
import java.util.Set;

public final class DefaultImpl {
    private DefaultImpl() {
    }

    private static class CircularRouterImpl implements Structure, PacketReceivedHandler {
        private final NetworkStructData.ConnectionSelectData enabledOutputs;

        public CircularRouterImpl(StructureControl structControl) {
            structControl.subscribeReceive(this);
            this.enabledOutputs = new NetworkStructData.ConnectionSelectData("Enabled outputs " + structControl.getStructure().name());
            structControl.getStructure().data().add(enabledOutputs);
        }

        private final Set<NetworkStructure> history = new HashSet<>();


        @Override
        public PacketReceivedResult onPacketReceived(StructureControl struct, NetworkPacket packet, NetworkStructure source, long flags) {
            if (!(packet instanceof ResourceToken token))
                return PacketReceivedResult.SKIPPED;
            var ports = struct.getStructure().ports();

            for (int i = 0; i < 2; i++) { // try one more time if not sent
                for (NetworkStructure port : ports) {
                    if (history.contains(port)) continue;

                    if (enabledOutputs.isDisabled(port))
                        continue;

                    struct.send(token, port, flags);
                    history.add(port);
                    return PacketReceivedResult.PROCESSED;
                }

                history.clear();
            }

            return PacketReceivedResult.SKIPPED;
        }
    }

    private static class CloudStorageRouter implements Structure, PacketReceivedHandler {
        public CloudStorageRouter(StructureControl inv) {
            inv.subscribeReceive(this);
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, NetworkStructure source, long flags) {
            if (!(packet instanceof ResourceToken token))
                return PacketReceivedResult.SKIPPED;
            var connections = structureControl.getStructure().ports();
            for (NetworkStructure connection : connections) {
                if (connection.isCloudStorage()) {
                    structureControl.send(token, connection, flags);
                    return PacketReceivedResult.PROCESSED;
                }
            }

            return PacketReceivedResult.SKIPPED;
        }
    }

    private static class OnDemandRouter implements Structure, PacketReceivedHandler {
        private final NetworkStructData.ConnectionSelectData enabledOutputs;
        private final Set<NetworkStructure> history = new HashSet<>();

        public OnDemandRouter(StructureControl struct) {
            struct.subscribeReceive(this);
            this.enabledOutputs = new NetworkStructData.ConnectionSelectData("Enabled outputs " + struct.getStructure().name());
            struct.getStructure().data().add(enabledOutputs);
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl struct, NetworkPacket packet, NetworkStructure source, long flags) {
            if (!(packet instanceof ResourceToken token))
                return PacketReceivedResult.SKIPPED;

            var ports = struct.getStructure().ports();
            var receivedTokenType = token.resourceType();

            for (int i = 0; i < 2; i++) { // try one more time if not sent
                for (NetworkStructure port : ports) {
                    if (!enabledOutputs.isDisabled(port))
                        continue;

                    var consumerData = port.findFistDataOfClass(NetworkStructData.ResourceData.class);
                    if (consumerData == null || !consumerData.getResourceTypes().contains(receivedTokenType)) continue;

                    if (history.contains(port)) continue;

                    struct.send(token, port, flags);
                    history.add(port);
                    return PacketReceivedResult.PROCESSED;
                }

                history.clear();
            }
            return PacketReceivedResult.SKIPPED;
        }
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
        return (arg1, _) -> new CircularRouterImpl(arg1);
    }

    @RegisterStructureCreator(name = "Circular resource processor")
    public static StructureCreators.Processor<?> circularResourceProcessor() {
        return (arg1, _) -> new CircularRouterImpl(arg1);
    }

    @RegisterPacketHandler(name = "On demand router")
    public static PacketHandlerCreator onDemandPacketHandler() {
        return OnDemandRouter::new;
    }

    @RegisterPacketHandler(name = "Circular router")
    public static PacketHandlerCreator circularRouterPacketHandler() {
        return CircularRouterImpl::new;
    }

    @RegisterPacketHandler(name = "Cloud Storage router")
    public static PacketHandlerCreator cloudStorageRouterPacketHandler() {
        return CloudStorageRouter::new;
    }
}