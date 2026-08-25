import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.api.model.logic.ResourceTokenStreamV2;

public class MinerImpl1 implements Structure {
    private static final ResourceTokenStreamV2 resourceTokenStream = ResourceTokenStreamV2.newStream()
            .cast(ResourceToken.class)
            .terminate((token, ctx) -> GameCtx.logger().println(token));

    public MinerImpl1(StructureControl structureControl) {

    }

    static {
        GameCtx.logger().println("hello world");
        GameCtx.instance().registerCreator("MinerImpl1", MinerImpl1::new);
    }

    @Override
    public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet,
            StructureControl source, long flags) {
        resourceTokenStream.start(packet, structureControl);
        return PacketReceivedResult.PROCESSED;
    }
}
