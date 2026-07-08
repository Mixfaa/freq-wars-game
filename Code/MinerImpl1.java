import com.mixfa.freq_wars.api.model.BandwidthPipe;
import com.mixfa.freq_wars.api.model.Inventory;
import com.mixfa.freq_wars.api.model.Structure;

class MinerImpl1 implements Structure {
    public MinerImpl1(Inventory inv, BandwidthPipe pipe, int cloudStoreId) {
        inv.onResourcesAccepted().add((type, amount) -> {
            var token = inv.take(type, amount);
            pipe.put(token, cloudStoreId, (result) -> {
                if (result.left() != null)
                    inv.put(result.left());
            });
        });
    }
}