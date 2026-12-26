package com.mixfa.freq_wars.api.enumeration;

public enum StructureType {
    MINER(5),
    PROCESSOR(10),
    TRANSMITTER(20),
    CLOUD_STORAGE(25),
    RADAR(30),
    HEALER(10),
    JAMMER(15),
    PORTABLE_JAMMER(15),
    OUTPOST(20),
    DATABASE(10),
    SOLAR_ARRAY(0),
    BATTERY(0),
    FUSION_REACTOR(40);

    public final float baseEmission;

    public static final StructureType[] VALUES = values();

    StructureType(float baseEmission) {
        this.baseEmission = baseEmission;
    }
}
