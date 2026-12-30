package com.mixfa.freq_wars.api.core;

import com.mixfa.freq_wars.api.*;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.enumeration.ProcessingModule;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.network.NetworkRouter;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.network.RoutingObserver;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.PortObjectMap;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.function.Function;

public interface Game {
    /** Checks terrain and occupancy at a tile, excluding costs and type-specific requirements. */
    default boolean canPlaceStructure(int x, int y) {
        throw new UnsupportedOperationException("Tile queries unavailable");
    }

    /** Deploy the same 2x2 or 3x3 miner available in the build menu, anchored at (x, y). */
    default <T extends Structure> T deployBigMiner(int x, int y, int side, StructureCreators.SimpleStructure<T> creator) {
        throw new UnsupportedOperationException("Big miners unavailable");
    }

    void putToCloudStorage(ResourceToken ot);

    <T extends Structure> T deployProcessor(int x, int y, StructureCreators.Processor<T> processorCreator);

    <T extends Structure> T deployMiner(int x, int y, StructureCreators.SimpleStructure<T> minerCreator);

    <T extends Structure> T deployStructure(int x, int y, StructureCreators.SimpleStructure<T> structureCreator);

    <T extends Structure> T deployTransmitter(int x, int y, StructureCreators.SimpleStructure<T> structureCreator);

    <T extends Structure> List<T> deployProcessors(int startX, int startY, int endX, int endY, StructureCreators.Processor<T> processorCreator);

    <T extends Structure> List<T> deployMiners(int startX, int startY, int endX, int endY, StructureCreators.SimpleStructure<T> minerCreator);

    <T extends Structure> T deployPortableJammer(int x, int y, StructureCreators.SimpleStructure<T> creator);

    <T extends Structure> T deployJammer(int x, int y, StructureCreators.Jammer<T> jammerCreator);

    <T extends Structure> T deployHealer(int x, int y, StructureCreators.SimpleStructure<T> structureCreator);

    <T extends Structure> T deployRadar(int x, int y, StructureCreators.Radar<T> structureCreator);

    void deployPower(int x, int y, StructureType type);

    void deployOutpost(int x, int y);

    void installModule(int x, int y, ProcessingModule module);

    void upgradeStructure(int x, int y);

    void upgradeStructure(int x, int y, StructurePrice preferableUpdate);

    void removeStructure(int x, int y);

    WorkloadProvider getWorkloadProvider();

    void registerCreator(String name, StructureCreators.Radar<?> radarCreator);

    void registerCreator(String name, StructureCreators.Processor<?> processorCreator);

    /** Offer a creator only for the specified type, including both sizes of miner. */
    default void registerCreator(StructureType type, String name, StructureCreators.SimpleStructure<?> creator) {
        registerCreator(name, creator);
    }

    void registerCreator(String name, StructureCreators.SimpleStructure<?> structureCreator);

    void registerCreator(String name, StructureCreators.Jammer<?> jammerCreator);

    /** Register a behavior class as a build option. Its packet handler is attached to the created structure. */
    default void registerCreator(String name, Class<? extends Behavior> behaviorClass) {
        var behaviorFactory = constructorFactory(behaviorClass);
        registerCreator(name, (StructureCreators.SimpleStructure<Behavior>) control -> {
            var behavior = behaviorFactory.apply(control);
            control.addPacketHandler(behavior);
            return behavior;
        });
    }

    void registerPacketHandler(String name, Function<StructureControl, PacketHandler> packetHandlerCreator);

    /** Register a packet handler class with either a StructureControl or no-argument constructor. */
    default void registerPacketHandler(String name, Class<? extends PacketHandler> packetHandlerClass) {
        registerPacketHandler(name, constructorFactory(packetHandlerClass));
    }

    void registerPacketRoutingPredicate(String name, Function<StructureControl, PacketRoutingPredicate> predicateCreator);

    default void registerPacketRoutingPredicate(String name, Class<? extends PacketRoutingPredicate> predicateClass) {
        registerPacketRoutingPredicate(name, constructorFactory(predicateClass));
    }

    void registerRoutingTargetSelector(String name, Function<StructureControl, RoutingTargetSelector> selectorCreator);

    default void registerRoutingTargetSelector(String name, Class<? extends RoutingTargetSelector> selectorClass) {
        registerRoutingTargetSelector(name, constructorFactory(selectorClass));
    }

    void registerRoutingObserver(String name, Function<StructureControl, RoutingObserver> observerCreator);

    default void registerRoutingObserver(String name, Class<? extends RoutingObserver> observerClass) {
        registerRoutingObserver(name, constructorFactory(observerClass));
    }

    private static <T> Function<StructureControl, T> constructorFactory(Class<? extends T> type) {
        var ref = new Object() {
            Constructor<? extends T> constructor;
            boolean takesControl;
        };
        try {
            try {
                ref.constructor = type.getDeclaredConstructor(StructureControl.class);
                ref.takesControl = true;
            } catch (NoSuchMethodException noControlConstructor) {
                ref.constructor = type.getDeclaredConstructor();
                ref.takesControl = false;
            }
        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException("Class " + type.getName()
                    + " must have a no-argument or StructureControl constructor", e);
        }
        if (!ref.constructor.trySetAccessible())
            throw new IllegalArgumentException("Constructor is inaccessible for " + type.getName());

        return control -> {
            try {
                return ref.takesControl ? ref.constructor.newInstance(control) : ref.constructor.newInstance();
            } catch (InvocationTargetException e) {
                throw new IllegalStateException("Constructor failed for " + type.getName(), e.getCause());
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Could not create " + type.getName(), e);
            }
        };
    }

    void addNotification(String title, String message, NotificationType type);

    default void addNotification(String title, String message, NotificationType type, List<RecoverableAction> actions) {
        addNotification(title, message, type);
    }

    default void addNotification(StructureControl structure, String title, String message,
                                 NotificationType type, List<RecoverableAction> actions) {
        addNotification(title, message, type, actions);
    }

    default void addNotification(StructureControl structure, String title, String message, NotificationType type) {
        addNotification(structure, title, message, type, List.of());
    }

    NetworkRouter networkRouter();

    Iterable<? extends StructureControl> allStructures();

    /** Lookup a structure by ID, or {@code null} if not present. */
    default StructureControl structure(int id) {
        for (var node : allStructures())
            if (node.id() == id) return node;
        return null;
    }
}
