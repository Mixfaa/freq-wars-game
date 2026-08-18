import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.PacketReceivedHandler;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.api.model.control.StructureControl;

 
public class MinerImpl1 implements Structure, PacketReceivedHandler {
    public MinerImpl1(StructureControl structureControl) {
        structureControl.subscribeReceive(this);
    }

    @Override
    public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
        GameCtx.logger().println("ABC " + packet);
        return PacketReceivedResult.SKIPPED;
    }
}

