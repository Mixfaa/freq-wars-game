package com.mixfa.freq_wars.internal.logic.core.impl;


import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.api.*;
import com.mixfa.freq_wars.api.core.Game;
import com.mixfa.freq_wars.api.core.WorkloadProvider;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.enumeration.ProcessingModule;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.PortObjectMap;
import com.mixfa.freq_wars.internal.logic.core.StructureFactory;
import com.mixfa.freq_wars.internal.logic.core.function.CoordsFunctions;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.task.TaskSystem;
import com.mixfa.freq_wars.internal.logic.ui.NotificationDisplay;
import com.mixfa.freq_wars.internal.logic.ui.StructureImplOptions;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@Getter
@Accessors(fluent = true)
public class GameImpl implements Game {
    private final CloudStorageSystem cloudStorageSystem;
    private final MapSystem mapSystem;
    private final StructureUpdateSystem structureUpdate;
    private final ResourceProcessingSystem resourceProcessingSystem;
    private final TaskSystem taskSystem;
    private final WorkloadProviderImpl workloadProvider;
    private final NetworkModel networkModel;

    public GameImpl(Engine eng) {
        cloudStorageSystem = eng.getSystem(CloudStorageSystem.class);
        mapSystem = eng.getSystem(MapSystem.class);
        structureUpdate = eng.getSystem(StructureUpdateSystem.class);
        resourceProcessingSystem = eng.getSystem(ResourceProcessingSystem.class);
        taskSystem = eng.getSystem(TaskSystem.class);
        workloadProvider = eng.getSystem(WorkloadProviderImpl.class);
        networkModel = eng.getSystem(NetworkModel.class);
    }


    @Override
    public void putToCloudStorage(ResourceToken ot) {
        cloudStorageSystem.putToStorage(ot);
    }

    @Override
    public <T extends Structure> T deployPortableJammer(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        return StructureFactory.deployPortableJammer(x, y, creator);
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
        resourceProcessingSystem.installModule(mapSystem.findEntity(x, y), module);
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
    public void createTask(int x, int y) {
        taskSystem.createRandomTask(x, y);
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
    public WorkloadProvider getWorkloadProvider() {
        return workloadProvider;
    }

    @Override
    public void registerCreator(String name, StructureCreators.Radar<?> radarCreator) {
        StructureImplOptions.registerCreator(name, radarCreator);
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

    @Override
    public void registerPacketHandler(String name, Function<StructureControl, PacketHandler> packetHandlerCreator) {
        StructureImplOptions.registerPacketHandlerCreator(name, packetHandlerCreator);
    }

    @Override
    public void addNotification(String title, String message, NotificationType type) {
        NotificationDisplay.instance.add(title, message, type);
    }

    @Override
    public void addNotification(String title, String message, NotificationType type, List<RecoverableAction> actions) {
        NotificationDisplay.instance.add(title, message, type, actions);
    }

    @Override
    public <T> PortObjectMap<T> createPortObjectMap(int structId) {
        return networkModel.createPortObjectMap(structId);
    }
}