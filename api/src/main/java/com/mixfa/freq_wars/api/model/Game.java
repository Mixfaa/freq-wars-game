package com.mixfa.freq_wars.api.model;

import com.mixfa.freq_wars.api.model.control.Router;

import java.util.List;
import java.util.function.Supplier;

public interface Game {
    void putToCloudStorage(ResourceToken ot);

    int cloudStorageInventoryId();

    <T extends Structure> T deployProcessor(int x, int y, StructureCreators.Processor<T> processorCreator);

    <T extends Structure> T deployMiner(int x, int y, StructureCreators.Miner<T> minerCreator);

    <T extends Structure> T deployStructure(int x, int y, StructureCreators.SimpleStructure<T> structureCreator);

    <T extends Structure> List<T> deployProcessors(int startX, int startY, int endX, int endY, StructureCreators.Processor<T> processorCreator);

    <T extends Structure> List<T> deployMiners(int startX, int startY, int endX, int endY, StructureCreators.Miner<T> minerCreator);

    void upgradeMiner(int x, int y, MinerLevel level);

    void upgradeMiner(Structure structure, MinerLevel level);

    void upgradeProcessor(int x, int y, ProcessorLevel level);

    void upgradeProcessor(Structure structure, ProcessorLevel level);

    void upgradeStructure(int x, int y);

    void upgradeStructure(Structure structure);

    void removeStructure(int x, int y);

    <T extends Structure> void removeStructure(T structure);

    Router deployTransmitter(int x, int y, Supplier<Router> routerCreator);

    Router deployRouter(int x, int y, Supplier<Router> routerCreator);
}

