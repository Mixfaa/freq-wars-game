package com.mixfa.freq_wars.internal.logic.core;


import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.internal.logic.core.function.CoordsFunctions;
import com.mixfa.freq_wars.internal.logic.damage.DamageSystem;
import com.mixfa.freq_wars.internal.logic.health.component.HealthSystem;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.InventorySystem;
import com.mixfa.freq_wars.internal.logic.mining.MiningSystem;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkNodeImpl;

import java.util.ArrayList;
import java.util.List;

public class GameImpl implements Game {
    private final CloudStorageSystem cloudStorageSystem;
    private final ResourceProcessingSystem resourceProcessingSystem;
    private final MiningSystem miningSystem;
    private final InventorySystem inventorySystem;
    private final MapSystem mapSystem;
    private final NetworkModel networkModel;
    private final DamageSystem damageSystem;
    private final HealthSystem healthSystem;

    public GameImpl(Engine eng) {
        cloudStorageSystem = eng.getSystem(CloudStorageSystem.class);
        resourceProcessingSystem = eng.getSystem(ResourceProcessingSystem.class);
        miningSystem = eng.getSystem(MiningSystem.class);
        mapSystem = eng.getSystem(MapSystem.class);
        inventorySystem = eng.getSystem(InventorySystem.class);
        networkModel = eng.getSystem(NetworkModel.class);
        damageSystem = eng.getSystem(DamageSystem.class);
        healthSystem = eng.getSystem(HealthSystem.class);
    }

    @Override
    public void putToCloudStorage(ResourceToken ot) {
        cloudStorageSystem.putToStorage(ot);
    }

    @Override
    public List<NetworkNodeImpl> getTable() {
        return networkModel.getTable();
    }

    @Override
    public <T extends Structure> T deployProcessor(int x, int y, StructureCreators.Processor<T> processorCreator) {
        return resourceProcessingSystem.deployResourceProcesor(x, y, processorCreator);
    }

    @Override
    public <T extends Structure> T deployMiner(int x, int y, StructureCreators.SimpleStructure<T> minerCreator) {
        return miningSystem.deployMiner(x, y, minerCreator);
    }

    @Override
    public <T extends Structure> T deployStructure(int x, int y, StructureCreators.SimpleStructure<T> structureCreator) {
        return inventorySystem.deployStructure(x, y, structureCreator);
    }

    @Override
    public <T extends Structure> T deployTransmitter(int x, int y, StructureCreators.SimpleStructure<T> structureCreator) {
        return inventorySystem.deployTransmitter(x, y, structureCreator);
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
    public <T extends Structure> List<T> deployMiners(int startX, int startY, int endX, int endY, StructureCreators.SimpleStructure<T> minerCreator) {
        return doMultiple(
                startX, startY,
                endX, endY,
                (i, j) -> deployMiner(i, j, minerCreator)
        );
    }

    @Override
    public <T extends Structure> T deployJammer(int x, int y, StructureCreators.Jammer<T> jammerCreator) {
        return damageSystem.deployJammer(x, y, jammerCreator);
    }

    @Override
    public <T extends Structure> T deployHealer(int x, int y, StructureCreators.SimpleStructure<T> structureCreator) {
        return healthSystem.deployHealer(x, y, structureCreator);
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
}