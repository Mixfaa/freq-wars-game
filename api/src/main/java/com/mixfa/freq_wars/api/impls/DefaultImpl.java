package com.mixfa.freq_wars.api.impls;

import com.mixfa.freq_wars.api.control.jammer.JammerControlUnit;
import com.mixfa.freq_wars.api.control.radar.RadarEvent;
import com.mixfa.freq_wars.api.control.radar.RadarTarget;
import com.mixfa.freq_wars.api.core.Game;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.api.utils.Utils;

import java.util.function.Function;

public final class DefaultImpl {
    private DefaultImpl() {
    }

    public static void registerDefaults(Game instance) {
        instance.registerCreator("Nop creator", _ -> new NopRouter());
        instance.registerCreator("Simple Jammer", SimpleJammer::new);
        instance.registerCreator("Circular router", ctrl -> packetHandlerAdapter(ctrl, CircularRouterImpl::new));
        instance.registerCreator("Radar boradcaster", (ctrl) -> packetHandlerAdapter(ctrl, RadarBroadcaster::new));
        instance.registerCreator("OnDemandRouter", ctrl -> packetHandlerAdapter(ctrl, OnDemandRouter::new));
        instance.registerCreator("Event parts router", ctrl -> packetHandlerAdapter(ctrl, EvenPartsRouter::new));

        instance.registerPacketHandler("Circular router", CircularRouterImpl::new);
        instance.registerPacketHandler("Cloud storage router", CloudStorageRouter::new);
        instance.registerPacketHandler("On demand router", OnDemandRouter::new);
        instance.registerPacketHandler("Radar broadcaster", RadarBroadcaster::new);
        instance.registerPacketHandler("Event parts router", EvenPartsRouter::new);
    }

    public static void init() {
        registerDefaults(GameCtx.instance());
    }

    private static Structure packetHandlerAdapter(StructureControl structureControl, Function<StructureControl, PacketHandler> packetHandlerCreator) {
        var structImpl = new NopStructrue();
        structureControl.addPacketHandler(packetHandlerCreator.apply(structureControl));

        return structImpl;
    }

    private static class RadarBroadcaster implements PacketHandler {
        public RadarBroadcaster(StructureControl structureControl) {
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
            if (packet instanceof RadarEvent) {
                for (StructureControl port : structureControl.ports()) {
                    if (port.structureType() != StructureType.JAMMER)
                        continue;

                    structureControl.send(port, packet, flags);
                }
                return PacketReceivedResult.PROCESSED;
            }

            return PacketReceivedResult.SKIPPED;
        }
    }

    private static class CircularRouterImpl implements PacketHandler {
        private final NetworkStructData.ConnectionSelectData enabledOutputs;

        private CircularRouterImpl(StructureControl structControl) {
            this.enabledOutputs = structControl.findFirstDataOfClassOrPut(
                    NetworkStructData.ConnectionSelectData.class,
                    ctrl -> new NetworkStructData.ConnectionSelectData("Enabled outputs " + ctrl.name())
            );
        }

        private int lastUsedPortIndex = -1;

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl struct, NetworkPacket packet, StructureControl source, long flags) {
            if (!(packet instanceof ResourceToken token))
                return PacketReceivedResult.SKIPPED;

            var portsList = struct.ports();
            if (portsList.isEmpty())
                return PacketReceivedResult.SKIPPED;

            var receivedTokenType = token.resourceType();
            int totalPorts = portsList.size();
            for (int i = 1; i <= totalPorts; i++) {
                int checkIndex = (lastUsedPortIndex + i) % totalPorts;
                StructureControl port = portsList.get(checkIndex);

                if (enabledOutputs.isDisabled(port))
                    continue;

                var invTokenAmount = struct.resources().getOrDefault(receivedTokenType, 0L);
                if (invTokenAmount != 0L)
                    token.put(struct.obtainToken(receivedTokenType, invTokenAmount));

                struct.send(port, token, flags);
                lastUsedPortIndex = checkIndex;

                return PacketReceivedResult.PROCESSED;
            }

            return PacketReceivedResult.SKIPPED;
        }
    }

    private static class CloudStorageRouter implements PacketHandler {
        public CloudStorageRouter(StructureControl structControl) {
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
            if (!(packet instanceof ResourceToken token))
                return PacketReceivedResult.SKIPPED;
            var connections = structureControl.ports();
            for (var connection : connections) {
                if (connection.isCloudStorage()) {
                    var receivedTokenType = token.resourceType();
                    var invTokenAmount = structureControl.resources().getOrDefault(receivedTokenType, 0L);
                    if (invTokenAmount != 0L)
                        token.put(structureControl.obtainToken(receivedTokenType, invTokenAmount));

                    structureControl.send(connection, token, flags);
                    return PacketReceivedResult.PROCESSED;
                }
            }

            return PacketReceivedResult.SKIPPED;
        }
    }

    private static class OnDemandRouter implements PacketHandler {
        private int lastUsedPortIndex = -1;

        public OnDemandRouter(StructureControl struct) {
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl struct, NetworkPacket packet, StructureControl source, long flags) {
            if (!(packet instanceof ResourceToken token))
                return PacketReceivedResult.SKIPPED;

            var portsList = struct.ports();
            if (portsList.isEmpty()) return PacketReceivedResult.SKIPPED;

            var enabledOutputs = struct.findFirstDataOfClassOr(
                    NetworkStructData.ConnectionSelectData.class,
                    NetworkStructData.ConnectionSelectData.AllEnabled.instance
            );

            var receivedTokenType = token.resourceType();
            int totalPorts = portsList.size();
            for (int i = 1; i <= totalPorts; i++) {
                int checkIndex = (lastUsedPortIndex + i) % totalPorts;
                var port = portsList.get(checkIndex);
                if (port == null) continue;

                if (enabledOutputs.isDisabled(port))
                    continue;

                var consumerData = port.findFirstDataOfClass(NetworkStructData.ResourceData.class);
                if (consumerData == null || !consumerData.getResourceTypes().contains(receivedTokenType))
                    continue;

                var invTokenAmount = struct.resources().getOrDefault(receivedTokenType, 0L);
                if (invTokenAmount != 0L)
                    token.put(struct.obtainToken(receivedTokenType, invTokenAmount));

                struct.send(port, token, flags);
                lastUsedPortIndex = checkIndex;

                return PacketReceivedResult.PROCESSED;
            }

            return PacketReceivedResult.SKIPPED;
        }
    }

    private static class NopStructrue implements Structure {

    }

    private static class NopRouter implements Structure, PacketHandler {
        @Override
        public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
            return PacketReceivedResult.SKIPPED;
        }
    }

    private static class SimpleJammer implements Structure, PacketHandler {
        private final JammerControlUnit jcu;

        private SimpleJammer(StructureControl structureControl, JammerControlUnit jcu) {
            this.jcu = jcu;
            structureControl.addPacketHandler(this);
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
            if (packet instanceof RadarEvent.TargetsEvent targetsEvent) {

                var myX = structureControl.x();
                var myY = structureControl.y();

                var nearestX = 0f;
                var nearestY = 0f;
                var nearestDist = Float.MAX_VALUE;

                if (!targetsEvent.targets.isEmpty()) {
                    for (RadarTarget target : targetsEvent.targets) {
                        var dist = Utils.distanceSq(myX, myY, target.posX(), target.posY());
                        if (dist < nearestDist) {
                            nearestDist = dist;
                            nearestX = target.posX();
                            nearestY = target.posY();
                        }
                    }
                    jcu.targetTo(nearestX, nearestY);
                }

                return PacketReceivedResult.PROCESSED;
            }
            return PacketReceivedResult.SKIPPED;
        }
    }

    private static class EvenPartsRouter implements PacketHandler {

        public EvenPartsRouter(StructureControl structureControl) {
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
            if (packet instanceof ResourceToken token) {

                var selectedOutputs = structureControl.findFirstDataOfClassOrPut(
                        NetworkStructData.ConnectionSelectData.class,
                        ctrl -> new NetworkStructData.ConnectionSelectData("Enabled outputs of " + ctrl.name())
                );

                var parts = 0;
                var initialAmount = token.amount();
                var ports = structureControl.ports();
                for (var port : ports)
                    if (selectedOutputs.isEnabled(port))
                        ++parts;

                long share = parts == 0 ? 0 : initialAmount / parts - 1;
                if (share > 0) {
                    for (var port : ports) {
                        if (selectedOutputs.isEnabled(port))
                            structureControl.send(port, token.take(share), flags);
                    }
                }

                structureControl.putTokenIfPossible(token);

                return PacketReceivedResult.PROCESSED;
            }
            return PacketReceivedResult.SKIPPED;
        }
    }
}