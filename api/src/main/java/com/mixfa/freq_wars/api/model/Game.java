package com.mixfa.freq_wars.api.model;

import com.mixfa.freq_wars.api.model.control.NetworkStructure;

import java.util.List;

public interface Game {
    void putToCloudStorage(ResourceToken ot);

    List<? extends NetworkStructure> getTable();

    <T extends Structure> T deployProcessor(int x, int y, StructureCreators.Processor<T> processorCreator);

    <T extends Structure> T deployMiner(int x, int y, StructureCreators.SimpleStructure<T> minerCreator);

    <T extends Structure> T deployStructure(int x, int y, StructureCreators.SimpleStructure<T> structureCreator);

    <T extends Structure> T deployTransmitter(int x, int y, StructureCreators.SimpleStructure<T> structureCreator);

    <T extends Structure> List<T> deployProcessors(int startX, int startY, int endX, int endY, StructureCreators.Processor<T> processorCreator);

    <T extends Structure> List<T> deployMiners(int startX, int startY, int endX, int endY, StructureCreators.SimpleStructure<T> minerCreator);

    <T extends Structure> T deployJammer(int x, int y, StructureCreators.Jammer<T> jammerCreator);

    <T extends Structure> T deployHealer(int x, int y, StructureCreators.SimpleStructure<T> structureCreator);

    void upgradeMiner(int x, int y, MinerLevel level);

    void upgradeMiner(Structure structure, MinerLevel level);

    void upgradeProcessor(int x, int y, ProcessorLevel level);

    void upgradeProcessor(Structure structure, ProcessorLevel level);

    void upgradeStructure(int x, int y);

    void upgradeStructure(Structure structure);

    void removeStructure(int x, int y);

    <T extends Structure> void removeStructure(T structure);


}