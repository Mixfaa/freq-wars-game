package com.mixfa.freq_wars.internal.logic.core;


import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.api.model.control.OnTickListener;
import com.mixfa.freq_wars.internal.logic.core.function.CoordsFunctions;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.task.TaskSystem;
import com.mixfa.freq_wars.internal.logic.ui.StructureImplOptions;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;

import java.util.*;

public class GameImpl implements Game {
    private final CloudStorageSystem cloudStorageSystem;
    private final MapSystem mapSystem;
    private final StructureUpdateSystem structureUpdate;
    private final ResourceProcessingSystem resourceProcessingSystem;
    private final TaskSystem taskSystem;

    private final Queue<Runnable> tasks = new LinkedList<>();

    private final Set<OnTickListener> onTickListeners = Collections.newSetFromMap(new WeakHashMap<>());

    public GameImpl(Engine eng) {
        cloudStorageSystem = eng.getSystem(CloudStorageSystem.class);
        mapSystem = eng.getSystem(MapSystem.class);
        structureUpdate = eng.getSystem(StructureUpdateSystem.class);
        resourceProcessingSystem = eng.getSystem(ResourceProcessingSystem.class);
        taskSystem = eng.getSystem(TaskSystem.class);
    }

    @Override
    public void putToCloudStorage(ResourceToken ot) {
        cloudStorageSystem.putToStorage(ot);
    }

    @Override
    public <T extends Structure> T deployProcessor(int x, int y, StructureCreators.Processor<T> processorCreator) {
        return StructureFactory.deployProcessor(x, y, processorCreator);
    }

    @Override
    public <T extends Structure> T deployRadar(int x, int y, StructureCreators.Radar<T> structureCreator) {
        return StructureFactory.deployRadar(x, y, structureCreator);
    }

    @Override
    public void installModule(int x, int y, ProcessingModule module) {
        resourceProcessingSystem.installModule(mapSystem.findEntity(x,y), module);
    }

    @Override
    public <T extends Structure> T deployMiner(int x, int y, StructureCreators.SimpleStructure<T> minerCreator) {
        return StructureFactory.deployMiner(x, y, minerCreator);
    }

    @Override
    public <T extends Structure> T deployStructure(int x, int y, StructureCreators.SimpleStructure<T> structureCreator) {
        return StructureFactory.deployStructure(x, y, structureCreator);
    }

    @Override
    public <T extends Structure> T deployTransmitter(int x, int y, StructureCreators.SimpleStructure<T> structureCreator) {
        return StructureFactory.deployTransmitter(x, y, structureCreator);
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
        return StructureFactory.deployJammer(x, y, jammerCreator);
    }

    @Override
    public <T extends Structure> T deployHealer(int x, int y, StructureCreators.SimpleStructure<T> structureCreator) {
        return StructureFactory.deployHealer(x, y, structureCreator);
    }

    @Override
    public void createTask() {
        taskSystem.createRandomTask();
    }

    @Override
    public void upgradeStructure(int x, int y) {
        structureUpdate.upgradeStruct(x, y);
    }

    @Override
    public void upgradeStructure(int x, int y, StructurePrice preferableUpdate) {
        structureUpdate.upgradeStruct(x, y, preferableUpdate);
    }

    @Override
    public void removeStructure(int x, int y) {
        mapSystem.removeStructure(x, y);
    }

    @Override
    public void registerWeakOnTickListener(OnTickListener listener) {
        onTickListeners.add(listener);
    }

    @Override
    public void unregisterWeakOnTickListener(OnTickListener listener) {
        onTickListeners.remove(listener);
    }

    @Override
    public void addTask(Runnable task) {
        tasks.add(task);
    }

    @Override
    public void registerCreator(String name, StructureCreators.Processor<?> processorCreator) {
        StructureImplOptions.registerCreator(name, processorCreator);
    }

    @Override
    public void registerCreator(String name, StructureCreators.SimpleStructure<?> structureCreator) {
        StructureImplOptions.registerCreator(name, structureCreator);
    }

    @Override
    public void registerCreator(String name, StructureCreators.Jammer<?> jammerCreator) {
        StructureImplOptions.registerCreator(name, jammerCreator);
    }

    public void onTick(float deltaTime) {
        while (!tasks.isEmpty()) {
            tasks.poll().run();
        }

        for (OnTickListener listener : onTickListeners) {
            try {
                listener.onTick(deltaTime);
            } catch (Exception e) {
                throw new GameException(e.getMessage(), e);
            }
        }
    }
}