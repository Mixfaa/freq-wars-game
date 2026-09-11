import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.logic.Modificators;
import com.mixfa.freq_wars.api.logic.PacketStream;
import com.mixfa.freq_wars.api.logic.Terminators;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.utils.Helper;

public class BalancingRedirector  implements Structure, PacketHandler {
    private static final PacketStream<NetworkPacket, ?> stream = PacketStream.start()
            .cast(ResourceToken.class)
            .modify(Modificators.takeAll())
            .modify(Modificators.bufferer(50))
            .terminate(Terminators.balancingSender());

    static {
        GameCtx.instance().registerCreator("BalancingRedirector",
                (ctrl) -> Helper.addHandlerAndReturn(ctrl, new BalancingRedirector()));
        GameCtx.instance().registerPacketHandler("BalancingRedirector", (ctrl) -> new BalancingRedirector());
    }

    @Override
    public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet,
            StructureControl source, long flags) {
        return stream.start(packet, structureControl, source);
    }
}