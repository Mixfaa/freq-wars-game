import com.mixfa.freq_wars.api.enumeration.RoutingType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.network.StructureControl;

public class MyRoutingPredicate implements PacketRoutingPredicate {
    @Override
    public RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct) {
        return RoutingType.ROUTE;
    }
}

