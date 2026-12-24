package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.esotericsoftware.kryo.Kryo;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.api.model.RoutedResourceToken;
import com.mixfa.freq_wars.api.model.RoutingData;
import com.mixfa.freq_wars.api.utils.Splitter;
import com.mixfa.freq_wars.internal.logic.core.impl.GameImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.core.StructureImplOptions;
import com.mixfa.freq_wars.internal.logic.ui.NotificationDisplay;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.core.impl.WebSocketLoggerImpl;
import com.mixfa.freq_wars.internal.logic.code_execution.HotSwapExecutionControl;
import com.mixfa.freq_wars.internal.logic.resource.ResourceTokenImpl;
import com.mixfa.freq_wars.internal.logic.serialization.serializer.TokenSerializer;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import jdk.jshell.Snippet;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class SessionTest {
    @Test
    void nestedRoutesPreserveTokenIdentityAcrossMergesAndSlotReuse() {
        var table = new TokenTable();
        var token = table.createToken(ResourceType.WIRE, 5, 3);
        var route = new RoutingData(new int[]{5, 6});
        var wrapped = new RoutedResourceToken(route, new RoutedResourceToken(route, token));
        assertSame(token, table.requireOwned(wrapped));
        assertThrows(GameException.class, () -> token.put(wrapped));
        var foreign = new TokenTable().createToken(ResourceType.WIRE, 5, 4);
        assertThrows(GameException.class, () -> token.put(new RoutedResourceToken(route, foreign)));
        assertEquals(3, token.amount());
        var recipient = table.createToken(ResourceType.WIRE, 5, 2);
        recipient.put(wrapped);
        assertEquals(5, recipient.amount());
        assertTrue(wrapped.consumed());
        var replacement = table.createToken(ResourceType.WIRE, 5, 1);
        assertEquals(token.id(), replacement.id());
        assertThrows(GameException.class, () -> table.requireOwned(wrapped));
    }

    @Test
    void mapsAndIdSequencesAreIndependent() {
        var left = new MapSystem();
        var right = new MapSystem();
        left.getWorldMapComponent().seed = 123;
        assertNotEquals(123, right.getWorldMapComponent().seed);
        var entities = new EntityFactory();
        entities.recover(400);
        assertEquals(401, Flags.extractId(entities.createEnemyEntity().flags));
        assertEquals(2, Flags.extractId(new EntityFactory().createEnemyEntity().flags));
    }

    @Test
    void consumedHandlesStayConsumedAndForeignTokensCannotMerge() {
        var type = ResourceType.values()[0];
        var table = new TokenTable();
        var token = table.createToken(type, 5, 20);
        var foreign = new TokenTable().createToken(type, 5, 30);
        assertThrows(GameException.class, () -> token.put(foreign));
        var part = token.take(8);
        assertEquals(12, token.amount());
        token.put(part);
        assertEquals(20, token.amount());
        var reused = table.createToken(type, 5, 3);
        assertEquals(part.id(), reused.id());
        assertTrue(part.consumed());
        assertThrows(GameException.class, () -> part.take(1));
        var all = token.take(20);
        assertTrue(token.consumed());
        assertEquals(20, all.amount());
        assertEquals(3, reused.amount());
    }

    @Test
    void splittingSmallAmountsCannotCreateEmptyOrNegativeTokens() {
        var table = new TokenTable();
        var token = table.createToken(ResourceType.METADATA, 5, 3);
        assertThrows(GameException.class, () -> token.take(-1));
        assertThrows(IllegalArgumentException.class, () -> Splitter.splitEven(token, 0));
        var parts = Splitter.splitEven(token, 5);
        assertEquals(3, parts.size());
        for (var part : parts) assertEquals(1, part.amount());
    }

    @Test
    void placementAndCreatorRegistrationAreScopedToOneEngine() {
        var engine = new Engine();
        var map = new MapSystem();
        engine.addSystem(map);
        var options = new StructureImplOptions();
        var game = new GameImpl(engine, new StructureFactory(engine, new EntityFactory(), null),
                options, new NotificationDisplay());
        var empty = WorldMapTile.empty();
        map.getWorldMapComponent().worldMap = new WorldMapTile[][]{{empty, WorldMapTile.obstacle()}};
        assertTrue(game.canPlaceStructure(0, 0));
        assertFalse(game.canPlaceStructure(0, 1));
        assertFalse(game.canPlaceStructure(-1, 0));
        empty.set(new Entity());
        assertFalse(game.canPlaceStructure(0, 0));
        assertThrows(GameException.class, () -> game.deployBigMiner(0, 0, 1, ctrl -> null));
        assertThrows(GameException.class, () -> game.deployBigMiner(0, 0, 2, ctrl -> null));
        assertTrue(options.getRoutingPredicates().isEmpty());
        DefaultImpl.registerDefaults(game);
        assertEquals(List.of("Resource demand", "Storage", "Core"),
                List.copyOf(options.getRoutingPredicates().keySet()));
        assertSame(DefaultImpl.Selector.RESOURCE_DEMAND, options.routingPredicate("Resource demand"));
        assertThrows(IllegalArgumentException.class, () -> game.registerRoutingPredicate("Core", (_, _) -> true));
        game.registerRoutingPredicate("Custom", (_, _) -> false);
        assertTrue(new StructureImplOptions().getRoutingPredicates().isEmpty());
        assertFalse(options.getPacketHandlerCreators().isEmpty());
        assertTrue(new StructureImplOptions().getPacketHandlerCreators().isEmpty());
    }

    private record LegacyToken(long id) {}

    @Test
    void tokenReferenceUsesOriginalRecordEncoding() {
        var kryo = new Kryo();
        kryo.setRegistrationRequired(false);
        kryo.setReferences(true);
        var table = new TokenTable();
        kryo.addDefaultSerializer(ResourceTokenImpl.class, new TokenSerializer(table));
        for (int i = 0; i < 300; i++) table.createToken(ResourceType.METADATA, 2, 1);
        var legacy = new Output(128);
        kryo.writeObject(legacy, new LegacyToken(299));
        var output = new Output(128);
        kryo.writeObject(output, table.resolve(299));
        assertArrayEquals(legacy.toBytes(), output.toBytes());
        assertSame(table.resolve(299), kryo.readObject(new Input(legacy.toBytes()), ResourceTokenImpl.class));
    }

    @Test
    void localShellInheritsCurrentSessionEvenAfterReplacement() {
        var provider = new HotSwapExecutionControl.Provider();
        try (var shell = provider.openShell()) {
            for (int i = 0; i < 2; i++) {
                var logger = new WebSocketLoggerImpl();
                GameCtx.initialize(null, logger);
                var result = shell.eval("System.identityHashCode(com.mixfa.freq_wars.api.core.GameCtx.logger())");
                var event = result.getFirst();
                assertEquals(Snippet.Status.VALID, event.status(), () -> shell.diagnostics(event.snippet())
                        .map(diagnostic -> diagnostic.getMessage(null)).collect(Collectors.joining("\n")));
                assertEquals(String.valueOf(System.identityHashCode(logger)), event.value());
            }
        } finally {
            GameCtx.clear();
        }
        assertNull(GameCtx.logger());
    }
}
