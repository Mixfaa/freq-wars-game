import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.PacketHandler;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.api.model.control.ResourceProcessingUnit;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.api.model.logic.Modificators;
import com.mixfa.freq_wars.api.model.logic.ResourceTokenStream;
import com.mixfa.freq_wars.api.model.logic.Terminators;

public class ProcessorImpl implements Structure, PacketHandler {
    private static final ResourceTokenStream stream = ResourceTokenStream.Builder.builder()
            .modify(Modificators.takeAll())
            .modify(Modificators.bufferer(50))
            .modify(Modificators.condition(((t, ctx) -> ctx.isSelfReceived()), Terminators.balancingSender(),Terminators.putToStorage()))
            .build();

    static {
        GameCtx.instance().registerCreator("ProcessorImpl",
                (StructureControl a, ResourceProcessingUnit b) -> {
                    var impl = new ProcessorImpl();
                    a.addPacketHandler(impl);
                    return impl;
                });
        GameCtx.instance().registerPacketHandler("ProcessorImpl handler", (structureControl) -> new ProcessorImpl());
    }

    @Override
    public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet,
            StructureControl source, long flags) {
        if (packet instanceof ResourceToken rt)
            stream.start(rt, structureControl, source);
        return PacketReceivedResult.PROCESSED;
    }

}