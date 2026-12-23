package com.mixfa.freq_wars.internal.logic.industry;

import com.badlogic.ashley.core.Component;
import com.mixfa.freq_wars.api.core.GameConstants;

public final class BatteryComponent implements Component {
    // One unit covers a 1 kW load for one simulation tick.
    public static final int CAPACITY = 3600 * GameConstants.TICKS_PER_SECOND;
    public int charge;
}
