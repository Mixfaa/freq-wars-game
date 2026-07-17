package com.mixfa.freq_wars.internal.logic.core;


import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.api.model.control.Router;
import com.mixfa.freq_wars.internal.logic.core.function.CoordsFunctions;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.mining.MiningSystem;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;
import com.mixfa.freq_wars.internal.logic.wire.OpticFiberSystem;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class GameImpl implements Game {
    private final CloudStorageSystem cloudStorageSystem;
    private final ResourceProcessingSystem resourceProcessingSystem;
    private final MiningSystem miningSystem;
    private final StructureSystem structureSystem;
    private final OpticFiberSystem opticFiberSystem;
    private final MapSystem mapSystem;

    public GameImpl(Engine eng) {
        cloudStorageSystem = eng.getSystem(CloudStorageSystem.class);
        resourceProcessingSystem = eng.getSystem(ResourceProcessingSystem.class);
        miningSystem = eng.getSystem(MiningSystem.class);
        structureSystem = eng.getSystem(StructureSystem.class);
        mapSystem = eng.getSystem(MapSystem.class);
        opticFiberSystem = eng.getSystem(OpticFiberSystem.class);
    }

    @Override
    public void putToCloudStorage(ResourceToken ot) {
        cloudStorageSystem.putToStorage(ot);
    }

    @Override
    public int cloudStorageInventoryId() {
        return cloudStorageSystem.inventoryId();
    }

    @Override
    public <T extends Structure> T deployProcessor(int x, int y, StructureCreators.Processor<T> processorCreator) {
        return resourceProcessingSystem.deployResourceProcesor(x, y, processorCreator);
    }

    @Override
    public <T extends Structure> T deployMiner(int x, int y, StructureCreators.Miner<T> minerCreator) {
        return miningSystem.deployMiner(x, y, minerCreator);
    }

    @Override
    public <T extends Structure> T deployStructure(int x, int y, StructureCreators.SimpleStructure<T> structureCreator) {
        return structureSystem.deployStructure(x, y, structureCreator);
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
    public void upgradeStructure(int x, int y) {
        upgradeStructure(mapSystem.findEntity(x, y));
    }

    @Override
    public void upgradeStructure(Structure structure) {
        upgradeStructure(mapSystem.findEntity(structure));
    }

    public void upgradeStructure(Entity ent) {
        if (ent == null) throw new GameException("Structure not found");

        var minerComp = MinerComponent.mapper.get(ent);
        if (minerComp != null) {
            var nextLevel = minerComp.level.nextLevel();
            if (nextLevel == null) return;
            miningSystem.upgradeMiner(ent, nextLevel);
        }

        var processorComp = ResourceProcessorComponent.mapper.get(ent);
        if (processorComp != null) {
            var nextLevel = processorComp.level().nextLevel();
            if (nextLevel == null) return;
            resourceProcessingSystem.upgradeProcessor(ent, nextLevel);
        }
    }

    @Override
    public void removeStructure(int x, int y) {
        mapSystem.removeStructure(x, y);
    }

    @Override
    public <T extends Structure> void removeStructure(T structure) {
        mapSystem.removeStructure(structure);
    }

    @Override
    public Router deployTransmitter(int x, int y, Supplier<Router> routerCreator) {
        return opticFiberSystem.deployTransmitter(x, y, routerCreator);
    }

    @Override
    public Router deployRouter(int x, int y, Supplier<Router> routerCreator) {
        return opticFiberSystem.deployRouter(x, y, routerCreator);
    }
}
