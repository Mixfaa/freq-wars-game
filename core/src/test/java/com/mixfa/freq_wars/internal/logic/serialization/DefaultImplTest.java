package com.mixfa.freq_wars.internal.logic.serialization;

import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.map.District;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.rendering.component.TextureComponent;
import com.mixfa.freq_wars.internal.logic.industry.ProductionStats;

import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.ProcessingModule;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.industry.BatteryComponent;
import com.mixfa.freq_wars.internal.logic.industry.PowerSystem;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.internal.logic.enemy.EnemySystem;
import com.mixfa.freq_wars.internal.logic.enemy.DefaultEnemyLogic;
import com.mixfa.freq_wars.internal.logic.core.impl.WorkloadProviderImpl;
import com.mixfa.freq_wars.internal.logic.logic.UpdatableLogicContext;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.project.AscensionSystem;
import com.mixfa.freq_wars.internal.logic.project.AscensionSystem.Phase;
import com.mixfa.freq_wars.internal.logic.structure.*;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.util.MapReferenceResolver;
import com.mixfa.freq_wars.api.control.radar.RadarEvent;
import com.mixfa.freq_wars.api.control.radar.RadarTarget;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.enumeration.ResourceConversion;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.api.model.RoutedResourceToken;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.internal.logic.wire.NetworkRouterImpl;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.*;
import com.mixfa.freq_wars.internal.logic.core.*;
import com.mixfa.freq_wars.internal.logic.core.impl.GameImpl;
import com.mixfa.freq_wars.internal.logic.core.impl.WebSocketLoggerImpl;
import com.mixfa.freq_wars.internal.logic.group.NameGenerator;
import com.mixfa.freq_wars.internal.logic.jammer.component.JammerComponent;
import com.mixfa.freq_wars.internal.logic.mining.MiningSystem;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.ui.NotificationDisplay;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static com.mixfa.freq_wars.api.enumeration.ResourceType.*;
import static com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel.connectNodes;
import static org.junit.jupiter.api.Assertions.*;

class DefaultImplTest {
    private final Engine engine = new Engine();
    private final EntityFactory entities = new EntityFactory();
    private final TokenTable tokens = new TokenTable();
    private final StructureImplOptions options = new StructureImplOptions();
    private final GameEvents events = new GameEvents();
    private final MapSystem map = new MapSystem();
    private final NetworkModel network = new NetworkModel(tokens, events, null);
    private final NotificationDisplay notifications = new NotificationDisplay();
    private final StructureSystem inventory = new StructureSystem(map, tokens, events);
    private final CloudStorageSystem storage = new CloudStorageSystem(entities, inventory, network);
    private final StructureUpdateSystem upgrades = new StructureUpdateSystem(map, storage);
    private GameImpl game;

    @BeforeEach
    void setup() {
        engine.addSystem(map);
        engine.addSystem(network);
        engine.addSystem(new NetworkRouterImpl(network.getEvents(), network));
        engine.addSystem(inventory);
        engine.addSystem(storage);
        engine.addSystem(new ResourceProcessingSystem(inventory, upgrades, storage));
        engine.addSystem(new QolSystem());
        map.initialize(42);
        storage.initialize(42);
        engine.addSystem(new WorkloadProviderImpl());
        game = new GameImpl(engine, new StructureFactory(engine, entities, new NameGenerator()), options, notifications, events);
        GameCtx.initialize(game, new WebSocketLoggerImpl());
        DefaultImpl.registerDefaults(game);
    }

    @AfterEach void clear() { GameCtx.clear(); }

    private void buildFirst(StructureType type, int x, int y) {
        options.buildOptions(type, game, x, y).getFirst().action().run();
    }

    private StructureControlImpl node(int x) {
        return StructureComponent.mapper.get(map.findEntity(x, 64)).structControl;
    }

    private StructureControlImpl router(int x, String name) {
        var option = options.buildOptions(StructureType.DATABASE, game, x, 64).stream()
                .filter(o -> o.text().equals(name)).findFirst().orElseThrow();
        option.action().run();
        return node(x);
    }

    private void tick(int ticks) {
        for (int i = 0; i < ticks; i++) engine.update(1f / 60);
    }

    @Test
    void routedResourcesKeepTheirRouteAndChangeOwnerAtEachHop() {
        var source = router(65, "Store locally");
        var relay = router(66, "Store locally");
        var destination = router(67, "Store locally");
        connectNodes(source, relay);
        connectNodes(relay, destination);
        var token = tokens.createToken(RAW_TRAFFIC, source.id(), 7);
        var router = game.networkRouter();
        assertThrows(GameException.class, () -> router.routeAll(source, token, (_, n, _) -> n != source));
        var routes = router.routeFirst(source, token, (_, n, _) -> n == destination);
        assertEquals(1, routes.size());
        var routed = routes.getFirst();
        assertInstanceOf(RoutedResourceToken.class, routed);
        assertThrows(GameException.class, () -> relay.queueSend(destination, routed, 0));
        relay.addPacketHandler((_, _, _, _) -> fail("In-transit tokens bypass handlers"));
        destination.addPacketHandler((_, packet, _, _) -> {
            assertSame(token, packet);
            return PacketReceivedResult.SKIPPED;
        });
        source.queueSend(relay, routed, 0);
        tick(60);
        assertEquals(destination.id(), token.inventoryId());
        assertTrue(token.consumed());
        assertEquals(7L, destination.resources().get(RAW_TRAFFIC));
        assertThrows(GameException.class, () -> source.queueSend(relay, routed, 0));
    }

    @Test
    void queuedRoutesCannotResendTransferredOrConsumedTokens() {
        var source = router(65, "Store locally");
        var first = router(66, "Store locally");
        var second = router(67, "Store locally");
        connectNodes(source, first);
        connectNodes(source, second);
        first.addPacketHandler((control, packet, from, flags) -> PacketReceivedResult.PROCESSED);
        var router = game.networkRouter();
        var token = tokens.createToken(RAW_TRAFFIC, source.id(), 3);
        source.queueSend(first, router.routeFirst(source, token, (_, n, _) -> n == first).getFirst(), 0);
        source.queueSend(second, router.routeFirst(source, token, (_, n, _) -> n == second).getFirst(), 0);
        var spent = tokens.createToken(RAW_TRAFFIC, source.id(), 2);
        source.queueSend(second, router.routeFirst(source, spent, (_, n, _) -> n == second).getFirst(), 0);
        spent.consume();
        tick(60);
        assertEquals(0, network.totalBackpressure());
        assertEquals(first.id(), token.inventoryId());
        assertFalse(token.consumed());
        assertTrue(second.resources().isEmpty());
    }

    @Test
    void globalAndMinerSpecificRegistrationsShareTheFirstNamedChoiceAcrossMinerSizes() {
        var behavior = new Structure() {};
        game.registerCreator(StructureType.MINER, "Survey", control -> behavior);
        game.registerCreator("Survey", control -> new Structure() {});

        var small = options.buildOptions(StructureType.MINER, game, 65, 64);
        var large = options.bigMinerOptions(game, 66, 64);
        assertEquals(small.stream().map(StructureImplOptions.Option::text).toList(),
                large.stream().map(StructureImplOptions.Option::text).toList());
        assertEquals(1, large.stream().filter(option -> option.text().equals("Survey")).count());
        map.getWorldMap()[65][64] = WorldMapTile.oreDeposit(RAW_TRAFFIC, 1);
        small.getLast().action().run();
        large.getLast().action().accept(2);
        assertSame(behavior, StructureComponent.mapper.get(map.findEntity(65, 64)).impl);
        assertSame(behavior, StructureComponent.mapper.get(map.findEntity(66, 64)).impl);
        assertSame(map.findEntity(66, 64), map.findEntity(67, 65));
    }

    @Test
    void firstChoicesRunAMineProcessorAndCoreWithoutScripts() {
        for (var type : StructureType.values()) {
            switch (type) {
                case CLOUD_STORAGE, OUTPOST, SOLAR_ARRAY, BATTERY, FUSION_REACTOR -> {}
                default -> assertFalse(options.buildOptions(type, game, 0, 0).isEmpty());
            }
        }
        engine.addSystem(new MiningSystem(inventory, upgrades));
        map.getWorldMap()[65][64] = WorldMapTile.oreDeposit(RAW_TRAFFIC, 1);
        buildFirst(StructureType.MINER, 65, 64);
        buildFirst(StructureType.PROCESSOR, 66, 64);
        var cpu = ResourceProcessorComponent.mapper.get(node(66).entity);
        cpu.resourceProcessingUnit.setConversion(ResourceConversion.PARSE_RAW_TRAFFIC);
        assertEquals(Set.of(RAW_TRAFFIC), node(66).findFirstDataOfClass(ResourceData.class).getResourceTypes());
        connectNodes(node(65), node(64));
        connectNodes(node(65), node(66));
        connectNodes(node(66), node(64));
        long initial = storage.resourcesUnsafe().get(METADATA);
        tick(224);
        assertEquals(initial + 2, storage.resourcesUnsafe().get(METADATA));
        cpu.setResourceConversion(ResourceConversion.DECOMPILE_EXECUTABLE);
        assertEquals(Set.of(EXECUTABLE_CODE), node(66).findFirstDataOfClass(ResourceData.class).getResourceTypes());
        tick(50);
        assertEquals(510, storage.resourcesUnsafe().get(RAW_TRAFFIC));
    }

    @Test
    void producerUsesRelayAndSurplusReturnsToCore() {
        map.getWorldMap()[65][64] = WorldMapTile.oreDeposit(RAW_TRAFFIC, 1);
        buildFirst(StructureType.MINER, 65, 64);
        buildFirst(StructureType.TRANSMITTER, 66, 64);
        var destination = router(67, "Store locally");
        var requests = new ResourceData("Receive traffic", Set.of(RAW_TRAFFIC));
        destination.data().add(requests);
        connectNodes(node(65), node(66));
        connectNodes(node(66), node(64));
        connectNodes(node(66), destination);
        inventory.sendOrThrow(RAW_TRAFFIC, 11, node(65).entity);
        tick(30);
        assertEquals(11L, destination.resources().get(RAW_TRAFFIC));
        requests.getResourceTypes().clear();
        inventory.sendOrThrow(RAW_TRAFFIC, 7, node(65).entity);
        tick(30);
        assertEquals(507L, storage.resourcesUnsafe().get(RAW_TRAFFIC));
        assertEquals(0, network.totalBackpressure());
    }

    @Test
    void splitsLeaveNoDustAndRespectEditedOutputsAndSource() {
        var source = router(65, "Store locally");
        var split = router(66, "Split equally");
        var left = router(67, "Store locally");
        var right = router(68, "Store locally");
        connectNodes(source, split);
        connectNodes(split, left);
        connectNodes(split, right);
        split.receive(source, tokens.createToken(RAW_TRAFFIC, split.id(), 5), 0);
        tick(30);
        assertEquals(3L, left.resources().get(RAW_TRAFFIC));
        assertEquals(2L, right.resources().get(RAW_TRAFFIC));
        assertTrue(source.resources().isEmpty());
        split.findFirstDataOfClass(ConnectionSelectData.class).getSelectedConnections().add(left.id());
        split.findFirstDataOfClass(NumberData.class).setValue(2);
        inventory.sendOrThrow(RAW_TRAFFIC, 1, split.entity);
        assertEquals(1L, split.resources().get(RAW_TRAFFIC));
        split.receive(source, tokens.createToken(RAW_TRAFFIC, split.id(), 1), 0);
        tick(15);
        assertEquals(4L, right.resources().get(RAW_TRAFFIC));
    }

    @Test
    void shareSettingsAndRoutingWorkAfterLoad(@TempDir Path dir) {
        var saves = new SerializationSystem(entities, tokens, notifications, new Kryo(new MapReferenceResolver()), map, storage);
        engine.addSystem(saves);
        var split = router(65, "Split by resource and port share");
        var left = router(66, "Store locally");
        var right = router(67, "Store locally");
        connectNodes(split, left);
        connectNodes(split, right);
        var shares = split.findFirstDataOfClass(BalancingData.class).getTable().get(CRYPTO_HASH);
        shares.put(left.id(), .25f);
        shares.put(right.id(), .5f);
        connectNodes(split, node(64));
        shares.put(node(64).id(), .25f);
        split.findFirstDataOfClass(ConnectionSelectData.class).getSelectedConnections().add(node(64).id());
        buildFirst(StructureType.PROCESSOR, 68, 64);
        var processor = ResourceProcessorComponent.mapper.get(node(68).entity);
        processor.setResourceConversion(ResourceConversion.PARSE_RAW_TRAFFIC);
        processor.resourceProcessingUnit.disable();
        node(68).findFirstDataOfClass(ResourceData.class).getResourceTypes().add(CRYPTO_HASH);
        var file = dir.resolve("share").toString();
        assertTrue(saves.saveGameTo(file));
        assertTrue(saves.recover(file));
        assertTrue(node(68).findFirstDataOfClass(ResourceData.class).getResourceTypes().contains(CRYPTO_HASH));
        var enabled = node(68).findFirstDataOfClass(BooleanData.class, flag -> flag.name().equals("Enabled"));
        assertFalse(enabled.value);
        enabled.value = true;
        assertTrue(ResourceProcessorComponent.mapper.get(node(68).entity).resourceProcessingUnit.isEnabled());
        assertFalse(node(65).findFirstDataOfClass(ConnectionSelectData.class).isEnabled(node(64)));
        assertEquals(.25f, node(65).findFirstDataOfClass(BalancingData.class).getTable().get(CRYPTO_HASH).get(node(64).id()));
        inventory.sendOrThrow(CRYPTO_HASH, 8, node(65).entity);
        tick(30);
        assertEquals(2L, node(66).resources().get(CRYPTO_HASH));
        assertEquals(4L, node(67).resources().get(CRYPTO_HASH));
        assertEquals(2L, node(65).resources().get(CRYPTO_HASH));
    }

    @Test
    void onDemandRouterCapsShipmentsToStockLimitAndFreeSpaceWithoutDrainingStoredOnSkip() {
        var sender = router(65, "Send only to requesting ports");
        var consumerA = router(66, "Store locally");
        var consumerB = router(67, "Store locally");
        DefaultImpl.addSupplySettings(consumerA);
        DefaultImpl.addSupplySettings(consumerB);
        consumerA.data().add(new ResourceData("Requests", Set.of(EXECUTABLE_CODE)));
        consumerB.data().add(new ResourceData("Requests", Set.of(EXECUTABLE_CODE)));
        consumerA.findFirstDataOfClass(NumberData.class, DefaultImpl.STOCK_LIMIT).setValue(100);
        consumerB.findFirstDataOfClass(NumberData.class, DefaultImpl.STOCK_LIMIT).setValue(100);
        connectNodes(sender, consumerA);
        connectNodes(sender, consumerB);

        // Pre-fill sender backlog and give consumerA 80 so it only needs 20, consumerB needs 100.
        inventory.putOrThrow(EXECUTABLE_CODE, 500, sender.entity);
        inventory.putOrThrow(EXECUTABLE_CODE, 80, consumerA.entity);

        // Send a 140 token through sender: consumerA gets 20 (capped at 100), consumerB gets 100 (capped at 100),
        // and the remaining 20 stays in sender (500 + 20 = 520) instead of flooding either consumer.
        inventory.sendOrThrow(EXECUTABLE_CODE, 140, sender.entity);
        tick(120);
        assertEquals(100L, consumerA.resources().get(EXECUTABLE_CODE));
        assertEquals(100L, consumerB.resources().get(EXECUTABLE_CODE));
        assertEquals(520L, sender.resources().get(EXECUTABLE_CODE));

        // Now neither consumer is requesting; add a fallback handler after OnDemandRouter and verify
        // OnDemandRouter returns SKIPPED without pulling sender's 520 stored stock into the incoming token.
        var seenAmounts = new java.util.ArrayList<Long>();
        sender.addPacketHandler((ctrl, packet, source, flags) -> {
            if (packet instanceof com.mixfa.freq_wars.api.model.ResourceToken rt) seenAmounts.add(rt.amount());
            return PacketReceivedResult.SKIPPED;
        });
        inventory.sendOrThrow(EXECUTABLE_CODE, 15, sender.entity);
        assertEquals(List.of(15L), seenAmounts);
        assertEquals(535L, sender.resources().get(EXECUTABLE_CODE));

        // Verify freeInventorySpace cap when STOCK_LIMIT is 0 (unlimited): never overflow/burn.
        consumerA.findFirstDataOfClass(NumberData.class, DefaultImpl.STOCK_LIMIT).setValue(0);
        long fillTo = consumerA.structureComponent().inventoryLimit - 30;
        inventory.putOrThrow(EXECUTABLE_CODE, fillTo - 100, consumerA.entity);
        assertEquals(30L, consumerA.freeInventorySpace());
        var burned = new java.util.concurrent.atomic.AtomicLong();
        events.subscribe(com.mixfa.freq_wars.internal.logic.events.GameEvent.Burned.class, e -> burned.addAndGet(e.amount()));
        inventory.sendOrThrow(EXECUTABLE_CODE, 50, sender.entity);
        tick(120);
        assertEquals(0L, burned.get());
        assertEquals(0L, consumerA.freeInventorySpace());
        assertEquals(555L, sender.resources().get(EXECUTABLE_CODE));
    }

    @Test
    void onDemandRouterPropagatesDemandThroughRelaysAndFlushesBufferedStockWithoutNewPackets() {
        var sender = router(65, "Send only to requesting ports");
        var relayA = router(66, "Send only to requesting ports");
        var relayB = router(67, "Send only to requesting ports");
        var consumer = router(68, "Store locally");
        DefaultImpl.addSupplySettings(consumer);
        consumer.data().add(new ResourceData("Requests", Set.of(EXECUTABLE_CODE)));
        consumer.findFirstDataOfClass(NumberData.class, DefaultImpl.STOCK_LIMIT).setValue(50);

        // Include a bidirectional cycle between relayA and relayB to verify cycle safety.
        connectNodes(sender, relayA);
        connectNodes(relayA, relayB);
        connectNodes(relayB, consumer);

        // Place stock directly into sender's buffer without delivering any packet to it.
        inventory.putOrThrow(EXECUTABLE_CODE, 200, sender.entity);
        tick(300);
        assertEquals(50L, consumer.resources().get(EXECUTABLE_CODE));
        assertEquals(150L, sender.resources().get(EXECUTABLE_CODE));
        assertEquals(0L, relayA.resources().getOrDefault(EXECUTABLE_CODE, 0L));
        assertEquals(0L, relayB.resources().getOrDefault(EXECUTABLE_CODE, 0L));

        // Consumer consumes 30; buffered stock automatically refills it to 50 with no incoming packet.
        inventory.takeOrThrow(EXECUTABLE_CODE, 30, consumer.entity);
        assertEquals(20L, consumer.resources().get(EXECUTABLE_CODE));
        tick(300);
        assertEquals(50L, consumer.resources().get(EXECUTABLE_CODE));
        assertEquals(120L, sender.resources().get(EXECUTABLE_CODE));
    }

    @Test
    void multiHopDemandRouterAndRequestingSelectorRouteAcrossPassiveHopsAndRespectLimits() {
        var sender = router(65, "Route to requesting nodes (multi-hop)");
        var passiveHop = router(66, "Store locally");
        var nearConsumer = router(67, "Store locally");
        var farConsumer = router(68, "Store locally");
        DefaultImpl.addSupplySettings(nearConsumer);
        DefaultImpl.addSupplySettings(farConsumer);
        nearConsumer.data().add(new ResourceData("Requests", Set.of(WIRE)));
        farConsumer.data().add(new ResourceData("Requests", Set.of(WIRE)));
        nearConsumer.findFirstDataOfClass(NumberData.class, DefaultImpl.STOCK_LIMIT).setValue(40);
        farConsumer.findFirstDataOfClass(NumberData.class, DefaultImpl.STOCK_LIMIT).setValue(30);

        connectNodes(sender, passiveHop);
        connectNodes(passiveHop, nearConsumer);
        connectNodes(nearConsumer, farConsumer);

        // Buffer 100 in sender; MultiHopDemandRouter flushes 40 to near and 30 to far through passiveHop.
        inventory.putOrThrow(WIRE, 100, sender.entity);
        tick(400);
        assertEquals(40L, nearConsumer.resources().get(WIRE));
        assertEquals(30L, farConsumer.resources().get(WIRE));
        assertEquals(30L, sender.resources().get(WIRE));
        assertEquals(0L, passiveHop.resources().getOrDefault(WIRE, 0L));

        // Also test UseRouter with RoutingTargetSelector.requesting() flushing buffered stock while sender
        // is also still connected: in-flight tracking guarantees farConsumer receives exactly 15 (total 30), not 30+15.
        var useSender = router(69, "UseRouter (node routing settings)");
        connectNodes(useSender, passiveHop);
        var routing = useSender.findFirstDataOfClass(RoutingData.class).getRoutingSettings();
        routing.predicates().add(com.mixfa.freq_wars.api.model.PacketRoutingPredicate.allPackets());
        routing.targetSelectors().add(com.mixfa.freq_wars.api.network.RoutingTargetSelector.requesting());
        inventory.takeOrThrow(WIRE, 15, farConsumer.entity);
        inventory.putOrThrow(WIRE, 50, useSender.entity);
        tick(400);
        assertEquals(30L, farConsumer.resources().get(WIRE));
        assertEquals(65L, sender.resources().get(WIRE) + useSender.resources().get(WIRE));

        // Now drain sender so only useSender has stock, verifying UseRouter + Requesting alone flushes exact demand.
        inventory.takeOrThrow(WIRE, sender.resources().get(WIRE), sender.entity);
        long useBefore = useSender.resources().get(WIRE);
        inventory.takeOrThrow(WIRE, 10, farConsumer.entity);
        tick(400);
        assertEquals(30L, farConsumer.resources().get(WIRE));
        assertEquals(useBefore - 10, useSender.resources().get(WIRE));
    }

    @Test
    void processorBufferFlushKeepsOwnRecipeInputsWhileFlushingOutputs() {
        buildFirst(StructureType.PROCESSOR, 65, 64);
        var cpu = node(65);
        var consumer = router(66, "Store locally");
        DefaultImpl.addSupplySettings(consumer);
        consumer.data().add(new ResourceData("Requests", Set.of(EXECUTABLE_CODE, METADATA)));
        consumer.findFirstDataOfClass(NumberData.class, DefaultImpl.STOCK_LIMIT).setValue(100);
        connectNodes(cpu, consumer);

        var proc = ResourceProcessorComponent.mapper.get(cpu.entity);
        proc.setResourceConversion(ResourceConversion.DECOMPILE_EXECUTABLE);
        // Disable CPU so it does not consume inputs during the test.
        proc.resourceProcessingUnit.disable();
        inventory.putOrThrow(EXECUTABLE_CODE, 25, cpu.entity);
        inventory.putOrThrow(METADATA, 15, cpu.entity);
        proc.resourceProcessingUnit.enable();
        // Flush buffered non-input METADATA while keeping recipe input EXECUTABLE_CODE;
        // tick 65 ticks (< 90 tick DECOMPILE_EXECUTABLE cycle) so transfer completes before any new output is produced.
        cpu.packetHandlers()[0].onTick(cpu);
        tick(65);
        assertEquals(15L, consumer.resources().get(METADATA));
        assertEquals(0L, consumer.resources().getOrDefault(EXECUTABLE_CODE, 0L));
    }

    @Test
    void networkDoesNotAutomaticallyRefillFromCore() {
        buildFirst(StructureType.HEALER, 65, 64);
        var healer = node(65);
        connectNodes(node(64), healer);
        tick(30);
        assertTrue(healer.resources().isEmpty());
        var requests = healer.findFirstDataOfClass(ResourceData.class).getResourceTypes();
        requests.clear();
        requests.add(METADATA);
        healer.findFirstDataOfClass(NumberData.class, DefaultImpl.STOCK_LIMIT).setValue(12);
        healer.findFirstDataOfClass(BooleanData.class, DefaultImpl.CORE_REFILL).setValue(true);
        tick(45);
        assertTrue(healer.resources().isEmpty());
        assertEquals(500L, storage.resourcesUnsafe().get(METADATA));
        assertEquals(500L, storage.resourcesUnsafe().get(EXECUTABLE_CODE));
        assertEquals(0, network.totalBackpressure());
    }

    @Test
    void useRouterIsAvailableForRadarAndAllBuildableStructures() {
        var name = "UseRouter (node routing settings)";
        for (var type : StructureType.values()) {
            switch (type) {
                case CLOUD_STORAGE, OUTPOST, SOLAR_ARRAY, BATTERY, FUSION_REACTOR -> {}
                default -> assertTrue(
                        options.buildOptions(type, game, 0, 0).stream().anyMatch(option -> option.text().equals(name)),
                        "Missing UseRouter option for " + type);
            }
        }
        var radarOption = options.buildOptions(StructureType.RADAR, game, 65, 64).stream()
                .filter(option -> option.text().equals(name)).findFirst().orElseThrow();
        radarOption.action().run();
        assertNotNull(node(65).findFirstDataOfClass(RoutingData.class));
    }

    @Test
    void radarAndJammerUseWorldCoordinates() {
        buildFirst(StructureType.RADAR, 65, 64);
        buildFirst(StructureType.JAMMER, 66, 64);
        connectNodes(node(65), node(66));
        record Target(float posX, float posY, float distance) implements RadarTarget {}
        var targets = new RadarEvent.TargetsEvent(List.of(new Target(1900, 2064, 0), new Target(2140, 2064, 0)));
        node(65).receive(node(65), targets, 0);
        tick(15);
        var angle = JammerComponent.mapper.get(node(66).entity).angle + JammerComponent.DAMAGE_ANGLE / 2f;
        assertEquals(0f, angle % 360, .01f);
    }

    @Test
    void outpostDoublesDistrictMiningAndRelaysToCore() {
        engine.addSystem(new MiningSystem(inventory, upgrades));
        var west = District.EXCHANGE;
        assertThrows(GameException.class, () -> game.deployOutpost(65, 64));
        game.deployOutpost(west.x, west.y);
        assertThrows(GameException.class, () -> game.deployOutpost(west.x + 1, west.y));
        assertEquals(250L, storage.resourcesUnsafe().get(HARDWARE_SCRAP));
        var ore = (WorldMapTile.OreDeposit) map.getWorldMap()[west.x + 3][west.y];
        buildFirst(StructureType.MINER, west.x + 3, west.y);
        connectNodes(node(west.x + 3), node(west.x));
        connectNodes(node(west.x), node(64));
        tick(200);
        assertEquals(500 + 2 * (long) (10 * ore.amountSpeedMultiplier), storage.resourcesUnsafe().get(RAW_TRAFFIC));
    }

    @Test
    void ascensionChecksSupplyAndOutpostsAndSurvivesReload(@TempDir Path dir) {
        class Waves extends EnemySystem {
            int count;
            Waves() { super(entities, map, null); }
            @Override public void spawnWave() { count++; }
        }
        var waves = new Waves();
        var project = new AscensionSystem(storage, inventory, waves);
        engine.addSystem(project);
        var saves = new SerializationSystem(entities, tokens, notifications, new Kryo(new MapReferenceResolver()), map, storage);
        engine.addSystem(saves);
        project.advance();
        assertEquals(Phase.FRAME, project.phase());
        var stock = storage.resourcesUnsafe();
        for (var resource : values()) stock.put(resource, 100_000L);
        project.advance();
        assertEquals(95_000L, stock.get(HARDWARE_SCRAP));
        assertFalse(project.ready());
        for (var district : District.values()) game.deployOutpost(district.x, district.y);
        assertFalse(project.ready());
        for (var district : District.values()) {
            var outpost = map.findEntity(district.x, district.y);
            connectNodes(StructureComponent.mapper.get(outpost).structControl, node(64));
        }
        for (int i = 0; i < 4; i++) project.advance();
        assertEquals(Phase.DEFENSE, project.phase());
        stock.put(RAW_TRAFFIC, 0L);
        long code = stock.get(EXECUTABLE_CODE);
        tick(1);
        assertEquals(code, stock.get(EXECUTABLE_CODE));
        assertEquals(Phase.READY, project.phase());
        stock.put(RAW_TRAFFIC, 30_000L);
        project.advance();
        tick(90);
        var file = dir.resolve("ascension").toString();
        assertTrue(saves.saveGameTo(file));
        HealthComponent.mapper.get(node(District.EXCHANGE.x).entity).health = 0;
        tick(1);
        assertEquals(Phase.READY, project.phase());
        assertTrue(saves.recover(file));
        assertEquals(4, project.online());
        assertEquals(new AscensionSystem.Progress(Phase.DEFENSE, 90), project.progress());
        tick(120 * 60 - 90);
        assertEquals(Phase.COMPLETE, project.phase());
        assertEquals(6, waves.count);
        assertEquals(18_000L, storage.resourcesUnsafe().get(RAW_TRAFFIC));
        tick(60);
        assertEquals(18_000L, storage.resourcesUnsafe().get(RAW_TRAFFIC));
    }

    private final PowerSystem power = new PowerSystem();
    private final ResearchSystem research = new ResearchSystem(storage, inventory);

    private void industry() {
        power.priority = -1;
        engine.addSystem(power);
        engine.addSystem(research);
    }

    @Test
    void firstSolarLineReportsOutputAndSpendingWithoutCountingTransfers() {
        industry();
        var stats = new ProductionStats(inventory.events);
        engine.addSystem(stats);
        engine.addSystem(new MiningSystem(inventory, upgrades));
        buildFirst(StructureType.MINER, 60, 64);
        buildFirst(StructureType.PROCESSOR, 62, 64);
        connectNodes(node(60), node(62));
        connectNodes(node(62), node(64));
        var cpu = ResourceProcessorComponent.mapper.get(node(62).entity);
        cpu.setResourceConversion(ResourceConversion.DRAW_WIRE);
        tick(15 * 60);
        var workload = game.getWorkloadProvider();
        assertTrue(workload.loadOf(node(62).id()) > 0);
        float[] samples = new float[10];
        workload.historyOf(node(62).id(), samples);
        assertEquals(workload.loadOf(node(62).id()), samples[9], 0.00001f);
        workload.historyOf(-1, samples);
        assertArrayEquals(new float[10], samples);
        var stock = storage.resourcesUnsafe();
        assertTrue(stock.get(WIRE) >= 69);
        assertEquals(stock.get(WIRE) * 4.0, stats.madePerMinute(WIRE));
        assertEquals(0, stats.spentPerMinute(WIRE));
        cpu.setResourceConversion(ResourceConversion.PRESS_PLATES);
        tick(20 * 60);
        assertTrue(stock.get(PLATE) >= 42);
        research.select(Technology.SOLAR);
        tick(15 * 60);
        game.deployPower(63, 64, StructureType.SOLAR_ARRAY);
        connectNodes(node(63), node(64));
        tick(10 * 60);
        assertEquals(170, power.grid(node(64).entity).generation);
        assertEquals(69, stats.spentPerMinute(WIRE));
        assertEquals(42, stats.spentPerMinute(PLATE));
    }

    @Test
    void researchWaitsForWholeBatchesAndUnlocksRecipes() {
        industry();
        var stock = storage.resourcesUnsafe();
        assertEquals(0, stock.getOrDefault(WIRE, 0L));
        buildFirst(StructureType.PROCESSOR, 65, 64);
        var cpu = ResourceProcessorComponent.mapper.get(node(65).entity);
        assertThrows(GameException.class, () -> research.select(Technology.LOGIC));
        assertThrows(GameException.class, () -> game.installModule(65, 64, ProcessingModule.ADVANCED_LOGIC_MODULE));
        assertThrows(GameException.class, () -> cpu.setResourceConversion(ResourceConversion.ETCH_BOARD));
        research.select(Technology.ELECTRONICS);
        tick(60);
        assertEquals(500L, stock.get(METADATA));
        stock.put(WIRE, 30L);
        tick(899);
        assertFalse(research.unlocked(Technology.ELECTRONICS));
        tick(1);
        assertEquals(425L, stock.get(METADATA));
        assertTrue(research.unlocked(Technology.ELECTRONICS));
        cpu.setResourceConversion(ResourceConversion.ETCH_BOARD);
        assertTrue(research.available(Technology.LOGIC));
        assertFalse(research.available(Technology.STORAGE));
    }

    @Test
    void isolatedProcessorFreezesItsCycleAndResumesWhenReconnected() {
        industry();
        buildFirst(StructureType.PROCESSOR, 65, 64);
        var cpu = ResourceProcessorComponent.mapper.get(node(65).entity);
        cpu.setResourceConversion(ResourceConversion.DRAW_WIRE);
        var resources = StructureComponent.mapper.get(node(65).entity).resources;
        resources.put(HARDWARE_SCRAP, 4L);
        tick(90);
        assertEquals(4L, resources.get(HARDWARE_SCRAP));
        assertEquals(1, power.offline);
        connectNodes(node(65), node(64));
        tick(31);
        assertEquals(30, cpu.timer.ticks());
        NetworkModel.disconnectNodes(node(65), node(64));
        tick(90);
        assertEquals(30, cpu.timer.ticks());
        connectNodes(node(65), node(64));
        tick(55);
        assertEquals(8L, storage.resourcesUnsafe().get(WIRE));
    }

    @Test
    void solarBatteryAndResearchResumeAtTheSavedTick(@TempDir Path dir) {
        industry();
        assertThrows(GameException.class, () -> game.deployPower(65, 64, StructureType.SOLAR_ARRAY));
        for (var type : values()) storage.resourcesUnsafe().put(type, 10000L);
        for (var tech : List.of(Technology.ELECTRONICS, Technology.SOLAR, Technology.STORAGE)) {
            research.select(tech);
            tick(tech.seconds * 60);
        }
        game.deployPower(65, 64, StructureType.SOLAR_ARRAY);
        game.deployPower(66, 64, StructureType.BATTERY);
        buildFirst(StructureType.PROCESSOR, 67, 64);
        connectNodes(node(65), node(66));
        connectNodes(node(66), node(67));
        var battery = node(66).entity.getComponent(BatteryComponent.class);
        research.select(Technology.LOGIC);
        tick(90);
        assertEquals(78 * 90, battery.charge);
        assertEquals(1, research.seconds(Technology.LOGIC));
        power.calculate(false);
        assertEquals(78 * 90, battery.charge);
        var saves = new SerializationSystem(entities, tokens, notifications, new Kryo(new MapReferenceResolver()), map, storage);
        engine.addSystem(saves);
        // Legacy saves also carried a serialized atlas ordinal on every structure.
        node(65).entity.add(new TextureComponent(1));
        String file = dir.resolve("grid").toString();
        assertTrue(saves.saveGameTo(file));
        tick(700);
        assertTrue(saves.recover(file));
        assertNull(node(65).entity.getComponent(TextureComponent.class));
        assertEquals(3090, power.time());
        assertEquals(Technology.LOGIC, research.active());
        battery = node(66).entity.getComponent(BatteryComponent.class);
        assertEquals(78 * 90, battery.charge);
        tick(30);
        assertEquals(2, research.seconds(Technology.LOGIC));
        tick(480);
        assertFalse(power.day());
        assertEquals(78 * 600, battery.charge);
        tick(60);
        // Solar produces 30% output (27 kW) at night: +15 kW/tick surplus over one 12 kW processor.
        assertEquals(78 * 600 + 15 * 60, battery.charge);
        // Add two more processors (36 kW total load > 27 kW night solar) to verify battery drain and depletion.
        buildFirst(StructureType.PROCESSOR, 68, 64);
        buildFirst(StructureType.PROCESSOR, 69, 64);
        connectNodes(node(67), node(68));
        connectNodes(node(68), node(69));
        battery.charge = 9;
        tick(1);
        assertEquals(0, power.offline);
        assertEquals(0, battery.charge);
        tick(1);
        assertEquals(1, power.offline);
    }

    @Test
    void overloadKeepsDefenseOnlineAndDisablingAProcessorRestoresCapacity() {
        industry();
        for (int x = 65; x < 71; x++) {
            buildFirst(StructureType.PROCESSOR, x, 64);
            connectNodes(node(x), node(64));
        }
        buildFirst(StructureType.RADAR, 71, 64);
        connectNodes(node(71), node(64));
        tick(1);
        assertEquals(82, power.demand);
        assertEquals(1, power.offline);
        assertTrue(node(71).isEnabled());
        ResourceProcessorComponent.mapper.get(node(65).entity).resourceProcessingUnit.disable();
        tick(1);
        assertEquals(70, power.demand);
        assertEquals(0, power.offline);
        assertFalse(node(65).isEnabled());
        for (int x = 66; x < 72; x++) assertTrue(node(x).isEnabled());
    }

    @Test
    void everyTechnologyCanBeResearchedFromDepositsAndEarlierRecipes() {
        industry();
        var resources = java.util.EnumSet.of(HARDWARE_SCRAP, RAW_TRAFFIC, EXECUTABLE_CODE, CRYPTO_HASH, SEALED_IDENTITIES);
        for (var tech : Technology.values()) {
            assertTrue(research.available(tech), tech.title);
            int before;
            do {
                before = resources.size();
                for (var recipe : ResourceConversion.values()) {
                    if (research.unlocked(Technology.required(recipe)) && resources.containsAll(recipe.input().keySet()))
                        resources.addAll(recipe.output().keySet());
                }
            } while (before != resources.size());
            assertTrue(resources.containsAll(tech.costPerSecond.keySet()), tech.title);
            tech.costPerSecond.forEach((resource, cost) -> storage.resourcesUnsafe().put(resource, cost * tech.seconds));
            research.select(tech);
            tick(tech.seconds * 60);
            assertTrue(research.unlocked(tech));
        }
        assertTrue(resources.containsAll(java.util.EnumSet.allOf(com.mixfa.freq_wars.api.enumeration.ResourceType.class)));
        for (var resource : values()) storage.resourcesUnsafe().put(resource, 500L);
        game.deployPower(65, 64, StructureType.FUSION_REACTOR);
        tick(1);
        assertEquals(300, power.grid(node(65).entity).generation);
    }

    @Test
    void earlierSaveRetainsInstalledTechnologyWithoutGrantingOtherBranches(@TempDir Path dir) {
        var saves = new SerializationSystem(entities, tokens, notifications, new Kryo(new MapReferenceResolver()), map, storage);
        engine.addSystem(saves);
        buildFirst(StructureType.PROCESSOR, 65, 64);
        var processor = ResourceProcessorComponent.mapper.get(node(65).entity);
        processor.processingModule = ProcessingModule.ADVANCED_LOGIC_MODULE;
        processor.setResourceConversion(ResourceConversion.COMPILE_SCRIPT);
        var file = dir.resolve("old").toString();
        assertTrue(saves.saveGameTo(file));
        industry();
        assertTrue(saves.recover(file));
        assertTrue(research.unlocked(Technology.LOGIC));
        assertTrue(research.unlocked(Technology.ELECTRONICS));
        assertFalse(research.unlocked(Technology.SOLAR));
        assertFalse(research.unlocked(Technology.QUANTUM));
    }

    @Test
    void enemyPrefersAFartherMinerOnlyWhileItEmitsMore() {
        var context = new UpdatableLogicContext();
        for (int x : List.of(65, 66)) {
            map.getWorldMap()[x][64] = WorldMapTile.oreDeposit(RAW_TRAFFIC, 1);
            buildFirst(StructureType.MINER, x, 64);
            context.onStructureAdded(node(x).entity);
        }
        var near = node(65).findFirstDataOfClass(BooleanData.class, flag -> flag.name().equals("Enabled"));
        near.value = false;
        var ai = new DefaultEnemyLogic();
        var position = PositionComponent.mapper.get(node(64).entity);
        var grid = map.getWorldMapComponent().navigation();
        tick(60);
        assertSame(node(66).entity, ai.selectTarget(position, true, grid, context, null).entity);
        near.value = true;
        tick(60);
        assertSame(node(65).entity, ai.selectTarget(position, true, grid, context, null).entity);
    }

    private static final class SelfReferencingHandler implements com.mixfa.freq_wars.api.network.PacketHandler {
        final com.mixfa.freq_wars.api.network.StructureControl owner;

        SelfReferencingHandler(com.mixfa.freq_wars.api.network.StructureControl owner) {
            this.owner = owner;
        }

        @Override
        public PacketReceivedResult onPacketReceived(com.mixfa.freq_wars.api.network.StructureControl control,
                                                     com.mixfa.freq_wars.api.model.NetworkPacket packet,
                                                     com.mixfa.freq_wars.api.network.StructureControl source,
                                                     long flags) {
            assertSame(control, owner);
            return PacketReceivedResult.SKIPPED;
        }
    }

    @Test
    void useRouterAndSelfReferencingHandlersSurviveSaveAndRecover(@TempDir Path dir) {
        var saves = new SerializationSystem(entities, tokens, notifications, new Kryo(new MapReferenceResolver()), map, storage);
        engine.addSystem(saves);

        var source = router(65, "UseRouter (node routing settings)");
        var destination = router(66, "Store locally");
        connectNodes(source, destination);
        var routing = source.findFirstDataOfClass(RoutingData.class).getRoutingSettings();
        routing.predicates().add(com.mixfa.freq_wars.api.model.PacketRoutingPredicate.allPackets());
        routing.targetSelectors().add(com.mixfa.freq_wars.api.network.RoutingTargetSelector.byStructureType(StructureType.DATABASE));
        source.addPacketHandler(new SelfReferencingHandler(source));

        var file = dir.resolve("use-router").toString();
        assertTrue(saves.saveGameTo(file));
        assertTrue(saves.recover(file));

        var recoveredSource = node(65);
        var recoveredDestination = node(66);
        var selfHandler = java.util.Arrays.stream(recoveredSource.packetHandlers())
                .map(w -> w.packetHandler)
                .filter(SelfReferencingHandler.class::isInstance)
                .map(SelfReferencingHandler.class::cast)
                .findFirst()
                .orElseThrow();
        assertSame(recoveredSource, selfHandler.owner);

        inventory.sendOrThrow(RAW_TRAFFIC, 9, recoveredSource.entity);
        tick(60);
        assertEquals(9L, recoveredDestination.resources().get(RAW_TRAFFIC));
    }
}
