import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.api.model.logic.PacketStream;
import com.mixfa.freq_wars.api.model.logic.Terminators;

public class BalancingMiner implements Structure {
    private static final PacketStream<NetworkPacket, ?> stream = PacketStream.start()
            .cast(ResourceToken.class)
            .terminate(Terminators.balancingSender());
        
                
    public BalancingMiner(StructureControl structureControl) {

    }

    static {
        GameCtx.instance().registerCreator("BalancingMiner", BalancingMiner::new);
    }

    @Override
    public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet,
            StructureControl source, long flags) {
        return stream.start(packet, structureControl, source);
    }
}
