package com.mixfa.freq_wars.api.core;

public interface WorkloadProvider {
    float loadOf(int structId);

    void historyOf(int structId, float[] history);
}