package com.mixfa.freq_wars.internal.logic.core;





import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.WorldGenerator;
import com.mixfa.freq_wars.internal.utils.Vector2i;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.map.PassiveExpiringMap;

import java.util.Collection;

@RequiredArgsConstructor
public class HeatMapService {
    private final MapSystem mapSystem;
    private final PassiveExpiringMap<Collection<Vector2i>, int[][]> cache = new PassiveExpiringMap<>(10000);

    public int[][] heatMap(Collection<Vector2i> pois) {
        var result = cache.compute(pois, (k, v) -> v == null ? WorldGenerator.generateDjikstraMap(
                mapSystem.getWorldMapComponent().worldMap,
                k
        ) : v);
        cache.keySet();
        return result;
    }
}
