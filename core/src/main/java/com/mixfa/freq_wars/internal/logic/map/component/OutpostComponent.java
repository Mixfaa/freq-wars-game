package com.mixfa.freq_wars.internal.logic.map.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.map.District;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.utils.Utils;

public final class OutpostComponent implements Component {
    private static final Family FAMILY = Family.all(OutpostComponent.class, HealthComponent.class).get();
    public final District district;

    public OutpostComponent(District district) {
        this.district = district;
    }

    public static Entity find(Engine engine, District district) {
        for (var entity : engine.getEntitiesFor(FAMILY))
            if (entity.getComponent(OutpostComponent.class).district == district) return entity;
        return null;
    }

    public static boolean linked(Entity outpost) {
        var ports = StructureComponent.mapper.get(outpost).structControl.ports();
        for (var port : ports.getOutputEntities())
            if (Flags.hasFlag(port.flags, Flags.CLOUD_STORAGE)) return true;
        return false;
    }

    public static boolean online(Engine engine, District district) {
        var entity = find(engine, district);
        return entity != null && HealthComponent.mapper.get(entity).isWorking() && Utils.isControlUnitEnabled(entity)
                && linked(entity);
    }
}
