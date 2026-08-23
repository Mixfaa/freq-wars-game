import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.PacketReceivedHandler;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.api.model.logic.ResourceTokenStream;

 
public class MinerImpl1 implements Structure, PacketReceivedHandler {
    private final ResourceTokenStream resourceTokenStream;
    
    public MinerImpl1(StructureControl structureControl) {
        structureControl.subscribeReceive(this);
        resourceTokenStream = new ResourceTokenStream.Builder.BuilderImpl()
            .filter((token, ctx) -> {
                return token.resourceType() == ResourceType.RAW_TRAFFIC;
            })
            .modify((token, ctx) -> {
                ctx.structureControl().putToken(token);
            })
            .terminate(null);        
    }

    @Override
    public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
    
        if (packet instanceof ResourceToken token)
            resourceTokenStream.start(token, structureControl);
        return PacketReceivedResult.PROCESSED;
    }
}

