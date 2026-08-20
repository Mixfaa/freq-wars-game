package com.mixfa.freq_wars.internal.logic.radar.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.TickTimer;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitComponent;
import com.mixfa.freq_wars.internal.logic.radar.RadarControlUnitImpl;
import com.mixfa.freq_wars.internal.utils.Utils;

public class RadarComponent implements Component {
    public final RadarControlUnitImpl controlUnit;

    public static final int RADAR_RADIUS_TILES = 15;
    public static final float RADAR_RADIUS = Utils.tileToGamePosX(RADAR_RADIUS_TILES);

    public static final TickTimer tickTimer = TickTimer.default2secTimer();

    public RadarComponent(ControlUnitComponent cuc) {
        this.controlUnit = new RadarControlUnitImpl(cuc);
    }

    public RadarComponent(Entity ent) {
        this.controlUnit = new RadarControlUnitImpl(ent);
    }

    public static final ComponentMapper<RadarComponent> mapper = ComponentMapper.getFor(RadarComponent.class);
}