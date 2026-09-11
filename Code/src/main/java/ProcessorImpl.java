import com.mixfa.freq_wars.api.control.processor.ResourceProcessingUnit;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.logic.Modificators;
import com.mixfa.freq_wars.api.logic.ResourceTokenStream;
import com.mixfa.freq_wars.api.logic.Terminators;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.api.network.StructureControl;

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