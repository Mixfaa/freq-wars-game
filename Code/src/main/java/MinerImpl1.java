import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.api.model.logic.ResourceTokenStream;
import com.mixfa.freq_wars.api.model.logic.Terminators;

public class MinerImpl1 implements Structure {
    private static final ResourceTokenStream resourceTokenStream = new ResourceTokenStream.Builder.BuilderImpl()
                .filter((token, ctx) -> token.resourceType() == ResourceType.SEALED_IDENTITIES)
                .terminate(new Terminators.CircleSender());

    public MinerImpl1(StructureControl structureControl) {
        
    }
    
    static {
        GameCtx.logger().println("hello world");
        GameCtx.instance().registerCreator("MinerImpl1", MinerImpl1::new);
    }

    @Override
    public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet,
            StructureControl source, long flags) {

        if (packet instanceof ResourceToken token)
            resourceTokenStream.start(token, structureControl);
        return PacketReceivedResult.PROCESSED;
    }
}
