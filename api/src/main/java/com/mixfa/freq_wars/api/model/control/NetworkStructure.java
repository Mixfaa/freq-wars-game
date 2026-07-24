package com.mixfa.freq_wars.api.model.control;

import com.mixfa.freq_wars.api.model.Ports;
import com.mixfa.freq_wars.api.model.StructureType;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;

import java.util.List;

public interface NetworkStructure {
    String name();

    StructureType structureType();

    NetworkStructureLevel structureLevel();

    Ports<?> ports();

    List<NetworkStructData> data();

    default <T extends NetworkStructData> T findFistDataOfClass(Class<T> clazz) {
        for (NetworkStructData datum : data())
            if (datum.getClass().equals(clazz))
                return (T) datum;

        return null;
    }

    boolean isWorking();

    default boolean isCloudStorage() {
        return false;
    }
}