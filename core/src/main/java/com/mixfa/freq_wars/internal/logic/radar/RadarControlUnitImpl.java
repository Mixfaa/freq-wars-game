package com.mixfa.freq_wars.internal.logic.radar;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.control.radar.RadarControlUnit;
import com.mixfa.freq_wars.api.model.control.radar.RadarEvent;
import com.mixfa.freq_wars.api.model.control.radar.RadarEventListener;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitComponent;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitImpl;
import com.mixfa.freq_wars.internal.logic.core.WebSocketLoggerImpl;

import java.util.ArrayList;
import java.util.List;

public class RadarControlUnitImpl extends ControlUnitImpl implements RadarControlUnit {
    public RadarControlUnitImpl(Entity entity) {
        super(entity);
    }

    public RadarControlUnitImpl(ControlUnitComponent cuc) {
        super(cuc);
    }
}