package com.mixfa.freq_wars.api.impls.routing;

import com.mixfa.freq_wars.api.core.Behavior;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.network.DemandCalculator;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.ConnectionSelectData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.NumberData;

import static com.mixfa.freq_wars.api.enumeration.StructureType.MINER;
import static com.mixfa.freq_wars.api.enumeration.StructureType.PROCESSOR;
import static com.mixfa.freq_wars.api.network.PacketReceivedResult.PROCESSED;
import static com.mixfa.freq_wars.api.network.PacketReceivedResult.SKIPPED;

/** Base class for built-in resource routers supporting batch thresholds and periodic buffer flushing. */
public abstract class ResourceRouter implements Behavior {
    protected ResourceRouter(StructureControl ctrl) {
        outputs(ctrl);
        ctrl.findFirstDataOfClassOrPut(NumberData.class, DefaultImpl.BATCH,
            _ -> new NumberData("Minimum shipment (0 = send immediately)", DefaultImpl.BATCH));
    }

    public static ConnectionSelectData outputs(StructureControl ctrl) {
        return ctrl.findFirstDataOfClassOrPut(ConnectionSelectData.class,
            _ -> new ConnectionSelectData("Output ports"));
    }

    @Override
    public final PacketReceivedResult onPacketReceived(StructureControl ctrl, NetworkPacket packet,
                                                       StructureControl source, long flags) {
        if (!(packet instanceof ResourceToken token) || !ctrl.isEnabled() || !ctrl.isHealthy()) return SKIPPED;
        // Producers receive their own production from the simulation. Keep delivered supplies local.
        if (source != ctrl && (ctrl.structureType() == PROCESSOR || ctrl.structureType() == MINER))
            return SKIPPED;
        var type = token.resourceType();
        long stored = ctrl.resources().getOrDefault(type, 0L);
        var batch = ctrl.findFirstDataOfClass(NumberData.class, DefaultImpl.BATCH);
        if (batch != null && stored + token.amount() < batch.getValue().longValue()) return SKIPPED;
        var selected = ctrl.findFirstDataOfClassOr(ConnectionSelectData.class, ConnectionSelectData.AllEnabled.instance);
        return route(ctrl, source, token, flags, selected);
    }

    protected boolean flushesBuffer() {
        return true;
    }

    @Override
    public final void onTick(StructureControl ctrl) {
        if (!flushesBuffer() || !ctrl.isEnabled() || !ctrl.isHealthy()) return;
        var resources = ctrl.resources();
        if (resources.isEmpty()) return;
        var batch = ctrl.findFirstDataOfClass(NumberData.class, DefaultImpl.BATCH);
        long minBatch = batch == null ? 0L : batch.getValue().longValue();
        var selected = ctrl.findFirstDataOfClassOr(ConnectionSelectData.class, ConnectionSelectData.AllEnabled.instance);
        boolean processor = ctrl.structureType() == PROCESSOR;

        for (var type : ResourceType.VALUES) {
            long stored = resources.getOrDefault(type, 0L);
            if (stored <= 0 || stored < minBatch) continue;
            if (processor && DemandCalculator.isRequestedLocally(ctrl, type)) continue;
            if (flushStored(ctrl, type, stored, selected)) return;
        }
    }

    protected abstract PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                                  long flags, ConnectionSelectData outputs);

    protected boolean flushStored(StructureControl ctrl, ResourceType type, long stored, ConnectionSelectData outputs) {
        return false;
    }

    public static boolean eligible(StructureControl port, StructureControl source, ConnectionSelectData outputs) {
        return DemandCalculator.eligiblePort(port, source, outputs);
    }

    public static void mergeStored(StructureControl ctrl, ResourceToken token) {
        var type = token.resourceType();
        long stored = ctrl.resources().getOrDefault(type, 0L);
        if (stored > 0) token.put(ctrl.obtainToken(type, stored));
    }

    /**
     * Builds a shipment token of up to {@code needed} units by taking from {@code token} first
     * (if not already fully sent) and topping up from {@code ctrl}'s stored inventory.
     * Returns {@code null} if nothing can be shipped.
     */
    protected static ResourceToken sliceShipment(StructureControl ctrl, ResourceToken token, boolean tokenSent, long needed) {
        var type = token.resourceType();
        if (!tokenSent) {
            long fromToken = Math.min(token.amount(), needed);
            long extraNeeded = needed - fromToken;
            long stored = ctrl.resources().getOrDefault(type, 0L);
            long fromStored = Math.min(stored, extraNeeded);
            if (fromToken == token.amount()) {
                if (fromStored > 0) token.put(ctrl.obtainToken(type, fromStored));
                return token;
            }
            return token.take(fromToken);
        }
        long stored = ctrl.resources().getOrDefault(type, 0L);
        long fromStored = Math.min(stored, needed);
        return fromStored > 0 ? ctrl.obtainToken(type, fromStored) : null;
    }

    public static PacketReceivedResult sendToCore(StructureControl ctrl, StructureControl source, ResourceToken token,
                                                  long flags, ConnectionSelectData outputs) {
        var core = ctrl.ports().outputs().selectFirstOrNull(port -> port.isCloudStorage() && eligible(port, source, outputs));
        if (core == null) return SKIPPED;
        mergeStored(ctrl, token);
        ctrl.queueSend(core, token, flags);
        return PROCESSED;
    }
}
