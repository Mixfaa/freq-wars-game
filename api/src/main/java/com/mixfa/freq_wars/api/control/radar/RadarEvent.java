package com.mixfa.freq_wars.api.control.radar;

import com.mixfa.freq_wars.api.model.NetworkPacket;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

public sealed interface RadarEvent extends NetworkPacket {
    @AllArgsConstructor
    @Data
    final class TargetsEvent implements RadarEvent {
        public List<RadarTarget> targets;
    }
}