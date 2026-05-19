package com.mixfa.freq_wars.internal.logic.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.model.BandwidthPipeLevel;
import com.mixfa.freq_wars.internal.logic.model.TransferRequest;

import java.util.ArrayDeque;
import java.util.Queue;

public class BandwidthComponent implements Component {
    public final Queue<TransferRequest> queue = new ArrayDeque<>();
    public BandwidthPipeLevel level;
    public float timer = 0;

    public BandwidthComponent(BandwidthPipeLevel level)  {
        this.level = level;
    }

    public static final ComponentMapper<BandwidthComponent> mapper = ComponentMapper.getFor(BandwidthComponent.class);
}

