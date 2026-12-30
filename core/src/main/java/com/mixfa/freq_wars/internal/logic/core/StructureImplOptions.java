package com.mixfa.freq_wars.internal.logic.core;

import com.mixfa.freq_wars.api.StructureCreators.Jammer;
import com.mixfa.freq_wars.api.StructureCreators.Processor;
import com.mixfa.freq_wars.api.StructureCreators.Radar;
import com.mixfa.freq_wars.api.StructureCreators.SimpleStructure;
import com.mixfa.freq_wars.api.core.Game;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.network.RoutingObserver;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.api.network.StructureControl;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;
import java.util.function.Function;

public final class StructureImplOptions {
    public record Option<T>(String text, T action) {}

    @FunctionalInterface
    private interface Deployment<C> {
        void deploy(Game game, int x, int y, C creator);
    }

    private static final class Catalog<C> {
        private final Map<String, C> creators = new LinkedHashMap<>();
        private final Deployment<C> deployment;
        private final Function<SimpleStructure<?>, C> adapt;

        Catalog(Deployment<C> deployment, Function<SimpleStructure<?>, C> adapt) {
            this.deployment = deployment;
            this.adapt = adapt;
        }

        static Catalog<SimpleStructure<?>> simple(Deployment<SimpleStructure<?>> deployment) {
            return new Catalog<>(deployment, Function.identity());
        }

        void registerSimple(String name, SimpleStructure<?> creator) {
            creators.putIfAbsent(name, adapt.apply(creator));
        }

        <T> List<Option<T>> options(Function<C, T> bind) {
            return creators.entrySet().stream()
                    .map(entry -> new Option<>(entry.getKey(), bind.apply(entry.getValue())))
                    .toList();
        }

        List<Option<Runnable>> at(Game game, int x, int y) {
            return options(creator -> () -> deployment.deploy(game, x, y, creator));
        }
    }

    private final Catalog<SimpleStructure<?>> miners = Catalog.simple(Game::deployMiner);
    private final Catalog<Processor<?>> processors = new Catalog<>(Game::deployProcessor,
            simple -> (control, unit) -> simple.create(control));
    private final Catalog<Radar<?>> radars = new Catalog<>(Game::deployRadar,
            simple -> (control, unit) -> simple.create(control));
    private final Catalog<Jammer<?>> jammers = new Catalog<>(Game::deployJammer,
            simple -> (control, unit) -> simple.create(control));

    private final Map<StructureType, Catalog<?>> catalogs = Map.of(
            StructureType.MINER, miners,
            StructureType.PROCESSOR, processors,
            StructureType.RADAR, radars,
            StructureType.JAMMER, jammers,
            StructureType.DATABASE, Catalog.simple(Game::deployStructure),
            StructureType.HEALER, Catalog.simple(Game::deployHealer),
            StructureType.TRANSMITTER, Catalog.simple(Game::deployTransmitter),
            StructureType.PORTABLE_JAMMER, Catalog.simple(Game::deployPortableJammer));

    public List<Option<Runnable>> buildOptions(StructureType type, Game game, int x, int y) {
        var catalog = catalogs.get(type);
        return catalog == null ? List.of() : catalog.at(game, x, y);
    }

    public List<Option<IntConsumer>> bigMinerOptions(Game game, int x, int y) {
        return miners.options(creator -> side -> game.deployBigMiner(x, y, side, creator));
    }

    public void registerCreator(StructureType type, String name, SimpleStructure<?> creator) {
        var catalog = catalogs.get(type);
        if (catalog == null) throw new IllegalArgumentException("Cannot build " + type);
        catalog.registerSimple(name, creator);
    }

    public void registerCreator(String name, SimpleStructure<?> creator) {
        for (var catalog : catalogs.values()) catalog.registerSimple(name, creator);
    }

    public void registerCreator(String name, Processor<?> creator) {
        processors.creators.putIfAbsent(name, creator);
    }

    public void registerCreator(String name, Radar<?> creator) {
        radars.creators.putIfAbsent(name, creator);
    }

    public void registerCreator(String name, Jammer<?> creator) {
        jammers.creators.putIfAbsent(name, creator);
    }

    private final Map<String, Function<StructureControl, PacketHandler>> packetHandlers = new LinkedHashMap<>();

    public void registerPacketHandlerCreator(String name, Function<StructureControl, PacketHandler> creator) {
        packetHandlers.putIfAbsent(name, creator);
    }

    public Map<String, Function<StructureControl, PacketHandler>> getPacketHandlerCreators() {
        return Collections.unmodifiableMap(packetHandlers);
    }

    private final Map<String, Function<StructureControl, PacketRoutingPredicate>> packetRoutingPredicates = new LinkedHashMap<>();

    public void registerPacketRoutingPredicate(String name, Function<StructureControl, PacketRoutingPredicate> creator) {
        packetRoutingPredicates.putIfAbsent(name, creator);
    }

    public Map<String, Function<StructureControl, PacketRoutingPredicate>> getPacketRoutingPredicateCreators() {
        return Collections.unmodifiableMap(packetRoutingPredicates);
    }

    private final Map<String, Function<StructureControl, RoutingTargetSelector>> routingTargetSelectors = new LinkedHashMap<>();

    public void registerRoutingTargetSelector(String name, Function<StructureControl, RoutingTargetSelector> creator) {
        routingTargetSelectors.putIfAbsent(name, creator);
    }

    public Map<String, Function<StructureControl, RoutingTargetSelector>> getRoutingTargetSelectorCreators() {
        return Collections.unmodifiableMap(routingTargetSelectors);
    }

    private final Map<String, Function<StructureControl, RoutingObserver>> routingObservers = new LinkedHashMap<>();

    public void registerRoutingObserver(String name, Function<StructureControl, RoutingObserver> creator) {
        routingObservers.putIfAbsent(name, creator);
    }

    public Map<String, Function<StructureControl, RoutingObserver>> getRoutingObserverCreators() {
        return Collections.unmodifiableMap(routingObservers);
    }
}
