package com.mixfa.freq_wars.api.model;

public interface WorkloadProvider {
    float loadOf(int structId);
    float[] historyOf(int structId);
}