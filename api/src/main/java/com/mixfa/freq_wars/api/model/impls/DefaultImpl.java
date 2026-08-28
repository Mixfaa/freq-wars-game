package com.mixfa.freq_wars.api.model.impls;

import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureType;
import com.mixfa.freq_wars.api.model.control.JammerControlUnit;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.api.model.control.radar.RadarControlUnit;
import com.mixfa.freq_wars.api.model.control.radar.RadarEvent;
import com.mixfa.freq_wars.api.model.control.radar.RadarTarget;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;

public final class DefaultImpl {
    private DefaultImpl() {
    }

    static {
        var instance = GameCtx.instance();
        instance.registerCreator("Circular router", CircularRouterImpl::new);
        instance.registerCreator("Cloud storage router", _ -> new CloudStorageRouter());
        instance.registerCreator("On demand router", OnDemandRouter::new);
        instance.registerCreator("Nop router", _ -> new NopRouter());
        instance.registerCreator("Simple Jammer", SimpleJammer::new);
        instance.registerCreator("Radar broadcaster", RadarBroadcaster::new);
    }

    public static void init() {

    }

    private static class RadarBroadcaster implements Structure {
        public RadarBroadcaster(StructureControl control, RadarControlUnit radarControlUnit) {
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
            if (!(packet instanceof RadarEvent)) {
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

    private static class CircularRouterImpl implements Structure {
        private final NetworkStructData.ConnectionSelectData enabledOutputs;

        public CircularRouterImpl(StructureControl structControl) {
            this.enabledOutputs = new NetworkStructData.ConnectionSelectData("Enabled outputs " + structControl.name());
            structControl.data().add(enabledOutputs);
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

    private static class CloudStorageRouter implements Structure {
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

    private static class OnDemandRouter implements Structure {
        private final NetworkStructData.ConnectionSelectData enabledOutputs;
        private int lastUsedPortIndex = -1;

        public OnDemandRouter(StructureControl struct) {
            this.enabledOutputs = new NetworkStructData.ConnectionSelectData("Enabled outputs " + struct.name());
            struct.data().add(enabledOutputs);
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl struct, NetworkPacket packet, StructureControl source, long flags) {
            if (!(packet instanceof ResourceToken token))
                return PacketReceivedResult.SKIPPED;

            var portsList = struct.ports();
            if (portsList.isEmpty()) return PacketReceivedResult.SKIPPED;

            var receivedTokenType = token.resourceType();
            int totalPorts = portsList.size();
            for (int i = 1; i <= totalPorts; i++) {
                int checkIndex = (lastUsedPortIndex + i) % totalPorts;
                var port = portsList.get(checkIndex);
                if (port == null) continue;

                if (enabledOutputs.isDisabled(port))
                    continue;

                var consumerData = port.findFistDataOfClass(NetworkStructData.ResourceData.class);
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

    private static class NopRouter implements Structure {

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
            return PacketReceivedResult.SKIPPED;
        }
    }

    private static class SimpleJammer implements Structure {
        private final JammerControlUnit jcu;

        private SimpleJammer(StructureControl structureControl, JammerControlUnit jcu) {
            this.jcu = jcu;
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
            if (packet instanceof RadarEvent.TargetsEvent targetsEvent) {

                if (!targetsEvent.targets.isEmpty()) {
                    var totalX = 0f;
                    var totalY = 0f;

                    for (RadarTarget target : targetsEvent.targets) {
                        totalX += target.posX();
                        totalY += target.posY();
                    }

                    var x = totalX / targetsEvent.targets.size();
                    var y = totalY / targetsEvent.targets.size();

                    jcu.targetTo(x, y);
                }

                return PacketReceivedResult.PROCESSED;
            }
            return PacketReceivedResult.SKIPPED;
        }
    }
}