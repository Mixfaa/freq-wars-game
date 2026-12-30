package com.mixfa.freq_wars.internal.logic.visibility;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.core.WorkloadProvider;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

public final class NetworkEmission {
    private NetworkEmission() {}

    public static float calculateEmission(Entity entity, WorkloadProvider workloadProvider) {
        var structCmp = StructureComponent.mapper.get(entity);
        if (structCmp == null || workloadProvider == null) return 0.0f;

        return structCmp.type.baseEmission * workloadProvider.loadOf(Flags.extractId(entity.flags));
    }

    public static float calculateTotalEmission(Iterable<Entity> structures, WorkloadProvider workloadProvider) {
        if (structures == null || workloadProvider == null) return 0.0f;
        float total = 0.0f;
        for (var entity : structures) {
            total += calculateEmission(entity, workloadProvider);
        }
        return total;
    }
}
