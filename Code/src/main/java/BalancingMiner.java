import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.Helper;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.PacketHandler;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.api.model.logic.Modificators;
import com.mixfa.freq_wars.api.model.logic.PacketStream;
import com.mixfa.freq_wars.api.model.logic.Terminators;

public class BalancingMiner implements Structure, PacketHandler {
    private static final PacketStream<NetworkPacket, ?> stream = PacketStream.start()
            .cast(ResourceToken.class)
            .modify(Modificators.takeAll())
            .modify(Modificators.bufferer(50))
            .terminate(Terminators.balancingSender());

    static {
        GameCtx.instance().registerCreator("BalancingMiner",
                (ctrl) -> Helper.addHandlerAndReturn(ctrl, new BalancingMiner()));
        GameCtx.instance().registerPacketHandler("BalancingMiner", (ctrl) -> new BalancingMiner());
    }

    @Override
    public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet,
            StructureControl source, long flags) {
        return stream.start(packet, structureControl, source);
    }
}
