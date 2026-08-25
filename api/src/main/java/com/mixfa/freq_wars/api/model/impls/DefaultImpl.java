package com.mixfa.freq_wars.api.model.impls;

import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.api.model.annotation.RegisterStructureCreator;
import com.mixfa.freq_wars.api.model.control.JammerControlUnit;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.api.model.control.radar.RadarEvent;
import com.mixfa.freq_wars.api.model.control.radar.RadarTarget;
import com.mixfa.freq_wars.api.model.logic.ResourceTokenStream;
import com.mixfa.freq_wars.api.model.logic.ResourceTokenStreamV2;
import com.mixfa.freq_wars.api.model.logic.Terminators;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;

public final class DefaultImpl {
    private DefaultImpl() {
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
        public CloudStorageRouter(StructureControl inv) {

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
        public NopRouter(StructureControl struct) {
        }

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

    public static class TestImpl implements Structure {
        private static final ResourceTokenStream resourceTokenStream = ResourceTokenStream.Builder.builder()
                .terminate(Terminators.balancingSender())
                .build();




        public TestImpl(StructureControl structureControl) {
            var v2 =  ResourceTokenStreamV2.newStream()
                    .cast(ResourceToken.class)
                    .filter(((token, context) -> true))
                    .terminate((token, context) -> {
                        System.out.println(token.resourceType());
                    });


            structureControl.data().add(new NetworkStructData.BalancingData("Balancing data"));
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
            if (packet instanceof ResourceToken token) {
                resourceTokenStream.start(token, structureControl);
            }
            return PacketReceivedResult.PROCESSED;
        }
    }

    @RegisterStructureCreator(name = "Simple jammer")
    public static StructureCreators.Jammer<?> simpleJammer() {
        return SimpleJammer::new;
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

    @RegisterStructureCreator(name = "Nop router")
    public static StructureCreators.SimpleStructure<?> nopRouter() {
        return NopRouter::new;
    }

    @RegisterStructureCreator(name = "Nop radar")
    public static StructureCreators.Radar<?> nopRadar() {
        return (a1, a2) -> new NopRouter(a1);
    }

    @RegisterStructureCreator(name = "Nop jammer router")
    public static StructureCreators.Jammer<?> nopJammerRouter() {
        return (a1, _) -> new NopRouter(a1);
    }

    @RegisterStructureCreator(name = "Nop processor router")
    public static StructureCreators.Processor<?> nopProcessorRouter() {
        return (a1, _) -> new NopRouter(a1);
    }

    @RegisterStructureCreator(name = "On demand processor")
    public static StructureCreators.Processor<?> onDemandProcessor() {
        return (a1, _) -> new OnDemandRouter(a1);
    }


}