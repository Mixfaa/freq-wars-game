package com.mixfa.freq_wars.internal.logic.model;

import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.internal.logic.system.*;

import java.util.ArrayList;
import java.util.List;


public class GameImpl implements Game {
    private final CloudStorageSystem cloudStorageSystem;
    private final BandwidthSystem bandwidthSystem;
    private final ResourceProcessingSystem resourceProcessingSystem;
    private final MiningSystem miningSystem;
    private final StructureSystem structureSystem;

    public GameImpl(Engine eng) {
        cloudStorageSystem = eng.getSystem(CloudStorageSystem.class);
        bandwidthSystem = eng.getSystem(BandwidthSystem.class);
        resourceProcessingSystem = eng.getSystem(ResourceProcessingSystem.class);
        miningSystem = eng.getSystem(MiningSystem.class);
        structureSystem = eng.getSystem(StructureSystem.class);
    }

    public void putToCloudStorage(ResourceToken ot) {
        cloudStorageSystem.putToStorage(ot);
    }

    public int cloudStorageInventoryId() {
        return cloudStorageSystem.inventoryId();
    }

    public BandwidthPipe deployPipe() {
        return bandwidthSystem.deployPipe();
    }


    public <T extends Structure> T deployProcessor(int x, int y, StructureCreators.Processor<T> processorCreator) {
        return resourceProcessingSystem.deployResourceProcesor(x, y, processorCreator);
    }

    public <T extends Structure> T deployMiner(int x, int y, StructureCreators.Miner<T> minerCreator) {
        return miningSystem.deployMiner(x, y, minerCreator);
    }

    private static <T extends Structure> List<T> doMultiple(
            int startX, int startY, int endX, int endY,
            CoordsFunctions.CoordsFunction<T> structurePlacer
    ) {
        var sX = Math.min(startX, endX);
        var sY = Math.min(startY, endY);
        var eX = Math.max(startX, endX);
        var eY = Math.max(startY, endY);

        var structures = new ArrayList<T>((eX - sX) * (eY - sY));

        for (int i = sX; i < eX; i++)
            for (int j = sY; j < eY; j++) {
                structures.add(structurePlacer.apply(i, j));
            }

        return structures;
    }

    @Override
    public <T extends Structure> List<T> deployProcessors(int startX, int startY, int endX, int endY, StructureCreators.Processor<T> processorCreator) {
        return doMultiple(
                startX, startY,
                endX, endY,
                (i, j) -> deployProcessor(i, j, processorCreator)
        );
    }

    @Override
    public <T extends Structure> List<T> deployMiners(int startX, int startY, int endX, int endY, StructureCreators.Miner<T> minerCreator) {
        return doMultiple(
                startX, startY,
                endX, endY,
                (i, j) -> deployMiner(i, j, minerCreator)
        );
    }

    @Override
    public void upgradeMiner(int x, int y, MinerLevel level) {
        miningSystem.upgradeMiner(x, y, level);
    }

    @Override
    public void upgradeMiner(Structure structure, MinerLevel level) {
        miningSystem.upgradeMiner(structure, level);
    }

    @Override
    public void upgradeProcessor(int x, int y, ProcessorLevel level) {
        resourceProcessingSystem.upgradeProcessor(x, y, level);
    }

    @Override
    public void upgradeProcessor(Structure structure, ProcessorLevel level) {
        resourceProcessingSystem.upgradeProcessor(structure, level);
    }

    @Override
    public void removeStructure(int x, int y) {
        structureSystem.removeStructure(x, y);
    }

    @Override
    public <T extends Structure> void removeStructure(T structure) {
        structureSystem.removeStructure(structure);
    }
}
