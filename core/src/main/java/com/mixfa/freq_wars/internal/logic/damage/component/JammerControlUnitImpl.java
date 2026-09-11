package com.mixfa.freq_wars.internal.logic.damage.component;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.control.jammer.JammerControlUnit;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitImpl;
import com.mixfa.freq_wars.internal.logic.jammer.component.JammerComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.utils.Utils;

public class JammerControlUnitImpl extends ControlUnitImpl implements JammerControlUnit {
    private final Entity entity;

    @Override
    public void targetTo(float x, float y) {
        var posCmp = PositionComponent.mapper.get(entity);
        var angle = Utils.angleBetween(posCmp.x, posCmp.y, x, y);
        JammerComponent.mapper.get(entity).angle = (float) angle - (JammerComponent.DAMAGE_ANGLE / 2f);
    }

    public JammerControlUnitImpl(Entity entity) {
        super(entity);
        this.entity = entity;
    }
}