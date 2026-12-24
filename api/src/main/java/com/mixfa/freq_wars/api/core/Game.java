package com.mixfa.freq_wars.api.core;

import com.mixfa.freq_wars.api.*;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.enumeration.ProcessingModule;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.network.NetworkRouter;
import com.mixfa.freq_wars.api.network.RoutingPredicate;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.PortObjectMap;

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

    void registerPacketHandler(String name, Function<StructureControl, PacketHandler> packetHandlerCreator);

    void addNotification(String title, String message, NotificationType type);

    default void addNotification(String title, String message, NotificationType type, List<RecoverableAction> actions) {
        addNotification(title, message, type);
    }

    <T> PortObjectMap<T> createPortObjectMap(int structId);

    /** Register or update a custom selector by its saved name. Built-in names are reserved. */
    void registerRoutingPredicate(String name, RoutingPredicate predicate);

    NetworkRouter networkRouter();
}
