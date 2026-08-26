import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.api.model.logic.ResourceTokenStreamV3;
import com.mixfa.freq_wars.api.model.logic.Terminators;

public class MinerImpl1 implements Structure {
    private static final ResourceTokenStreamV3<NetworkPacket, ?> stream = ResourceTokenStreamV3.start()
            .cast(ResourceToken.class)
            .terminate(Terminators.putToStorage());

    public MinerImpl1(StructureControl structureControl) {

    }

    static {
        GameCtx.instance().registerCreator("MinerImpl1", MinerImpl1::new);
    }

    @Override
    public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet,    StructureControl source, long flags) {
        return stream.start(packet, structureControl);
    }
}
