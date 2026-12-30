package com.mixfa.freq_wars.internal.logic.core.impl;

import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.api.*;
import com.mixfa.freq_wars.api.core.Game;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.core.WorkloadProvider;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.enumeration.ProcessingModule;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.network.NetworkRouter;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.network.RoutingObserver;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.internal.logic.core.StructureFactory;
import com.mixfa.freq_wars.internal.logic.core.function.CoordsFunctions;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.events.NotificationSink;
import com.mixfa.freq_wars.internal.logic.core.StructureImplOptions;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.wire.NetworkRouterImpl;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;


@Accessors(fluent = true)
public class GameImpl implements Game {
    private final CloudStorageSystem cloudStorageSystem;
    private final MapSystem mapSystem;
    private final StructureUpdateSystem structureUpdate;
    private final ResourceProcessingSystem resourceProcessingSystem;
    private final WorkloadProviderImpl workloadProvider;
    private final NetworkModel networkModel;
    private final NetworkRouter networkRouter;
    private final StructureFactory structures;
    private final StructureImplOptions options;
    private final NotificationSink notifications;
    @Getter
    private final GameEvents gameEvents;

    public GameImpl(Engine eng, StructureFactory structures, StructureImplOptions options, NotificationSink notifications, GameEvents gameEvents) {
        this.options = options;
        this.notifications = notifications;
        this.structures = structures;
        this.gameEvents = gameEvents;
        cloudStorageSystem = eng.getSystem(CloudStorageSystem.class);
        mapSystem = eng.getSystem(MapSystem.class);
        structureUpdate = eng.getSystem(StructureUpdateSystem.class);
        resourceProcessingSystem = eng.getSystem(ResourceProcessingSystem.class);
        workloadProvider = eng.getSystem(WorkloadProviderImpl.class);
        networkModel = eng.getSystem(NetworkModel.class);
        networkRouter = eng.getSystem(NetworkRouterImpl.class);
    }

    public static GameImpl castCurrent() {
        return (GameImpl) GameCtx.instance();
    }

    @Override
    public void putToCloudStorage(ResourceToken ot) {
        cloudStorageSystem.putToStorage(ot);
    }

    @Override
    public <T extends Structure> T deployPortableJammer(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        return structures.deployPortableJammer(x, y, creator);
    }

    @Override
    public <T extends Structure> T deployProcessor(int x, int y, StructureCreators.Processor<T> processorCreator) {
        return structures.deployProcessor(x, y, processorCreator);
    }

    @Override
    public <T extends Structure> T deployRadar(int x, int y, StructureCreators.Radar<T> structureCreator) {
        return structures.deployRadar(x, y, structureCreator);
    }

    @Override
    public boolean canPlaceStructure(int x, int y) {
        return mapSystem.canDeployOnTile(x, y);
    }

    @Override
    public <T extends Structure> T deployBigMiner(int x, int y, int side, StructureCreators.SimpleStructure<T> creator) {
        return structures.deployBigMiner(x, y, side, creator);
    }

    @Override
    public void installModule(int x, int y, ProcessingModule module) {
        resourceProcessingSystem.installModule(mapSystem.findEntity(x, y), module);
    }

    @Override
    public <T extends Structure> T deployMiner(int x, int y, StructureCreators.SimpleStructure<T> minerCreator) {
        return structures.deployMiner(x, y, minerCreator);
    }

    @Override
    public <T extends Structure> T deployStructure(int x, int y, StructureCreators.SimpleStructure<T> structureCreator) {
        return structures.deployStructure(x, y, structureCreator);
    }

    @Override
    public <T extends Structure> T deployTransmitter(int x, int y, StructureCreators.SimpleStructure<T> structureCreator) {
        return structures.deployTransmitter(x, y, structureCreator);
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
        return structures.deployJammer(x, y, jammerCreator);
    }

    @Override
    public <T extends Structure> T deployHealer(int x, int y, StructureCreators.SimpleStructure<T> structureCreator) {
        return structures.deployHealer(x, y, structureCreator);
    }

    @Override
    public void deployPower(int x, int y, StructureType type) {
        structures.deployPower(x, y, type);
    }

    @Override
    public void deployOutpost(int x, int y) {
        structures.deployOutpost(x, y);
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
        options.registerCreator(name, radarCreator);
    }

    @Override
    public void registerCreator(String name, StructureCreators.Processor<?> processorCreator) {
        options.registerCreator(name, processorCreator);
    }

    @Override
    public void registerCreator(StructureType type, String name, StructureCreators.SimpleStructure<?> creator) {
        options.registerCreator(type, name, creator);
    }

    @Override
    public void registerCreator(String name, StructureCreators.SimpleStructure<?> structureCreator) {
        options.registerCreator(name, structureCreator);
    }

    @Override
    public void registerCreator(String name, StructureCreators.Jammer<?> jammerCreator) {
        options.registerCreator(name, jammerCreator);
    }

    @Override
    public void registerPacketHandler(String name, Function<StructureControl, PacketHandler> packetHandlerCreator) {
        options.registerPacketHandlerCreator(name, packetHandlerCreator);
    }

    @Override
    public void registerPacketRoutingPredicate(String name, Function<StructureControl, PacketRoutingPredicate> predicateCreator) {
        options.registerPacketRoutingPredicate(name, predicateCreator);
    }

    @Override
    public void registerRoutingTargetSelector(String name, Function<StructureControl, RoutingTargetSelector> selectorCreator) {
        options.registerRoutingTargetSelector(name, selectorCreator);
    }

    @Override
    public void registerRoutingObserver(String name, Function<StructureControl, RoutingObserver> observerCreator) {
        options.registerRoutingObserver(name, observerCreator);
    }

    @Override
    public void addNotification(String title, String message, NotificationType type) {
        notifications.add(title, message, type);
    }

    @Override
    public void addNotification(String title, String message, NotificationType type, List<RecoverableAction> actions) {
        notifications.add(title, message, type, actions);
    }

    @Override
    public void addNotification(StructureControl structure, String title, String message,
                                NotificationType type, List<RecoverableAction> actions) {
        notifications.addForStructure(structure, title, message, type, actions);
    }

    @Override
    public NetworkRouter networkRouter() {
        return networkRouter;
    }

    @Override
    public Iterable<? extends StructureControl> allStructures() {
        return networkModel.getNodes();
    }

    @Override
    public StructureControl structure(int id) {
        return networkModel.node(id);
    }
}
