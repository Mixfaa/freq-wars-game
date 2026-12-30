package com.mixfa.freq_wars.internal.logic.serialization;

import com.badlogic.ashley.core.Engine;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.util.MapReferenceResolver;
import com.mixfa.freq_wars.api.control.radar.RadarEvent;
import com.mixfa.freq_wars.api.control.radar.RadarTarget;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.ProcessorLevel;
import com.mixfa.freq_wars.api.enumeration.ResourceConversion;
import com.mixfa.freq_wars.api.enumeration.RoutingType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.network.RoutingObserver;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.BooleanData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.ChannelData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.NumberData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.ResourceData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.RoutingData;
import com.mixfa.freq_wars.api.nsdata.RoutingSettings;
import com.mixfa.freq_wars.internal.logic.core.*;
import com.mixfa.freq_wars.internal.logic.core.impl.GameImpl;
import com.mixfa.freq_wars.internal.logic.core.impl.WebSocketLoggerImpl;
import com.mixfa.freq_wars.internal.logic.core.impl.WorkloadProviderImpl;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.group.NameGenerator;
import com.mixfa.freq_wars.internal.logic.jammer.component.JammerComponent;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.ui.NotificationDisplay;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.wire.NetworkRouterImpl;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static com.mixfa.freq_wars.api.enumeration.ResourceType.*;
import static com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel.connectNodes;
import static com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel.disconnectNodes;
import static org.junit.jupiter.api.Assertions.*;

class PubSubRoutingTest {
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

    @AfterEach
    void clear() {
        GameCtx.clear();
    }

    private StructureControlImpl node(int x, int y) {
        return StructureComponent.mapper.get(map.findEntity(x, y)).structControl;
    }

    private StructureControlImpl build(StructureType type, int x, int y, String optionName) {
        var opt = options.buildOptions(type, game, x, y).stream()
            .filter(o -> o.text().equals(optionName))
            .findFirst()
            .orElseThrow(() -> new AssertionError("Missing option " + optionName + " for " + type));
        opt.action().run();
        return node(x, y);
    }

    private StructureControlImpl buildFirst(StructureType type, int x, int y) {
        options.buildOptions(type, game, x, y).getFirst().action().run();
        return node(x, y);
    }

    private void tick(int ticks) {
        for (int i = 0; i < ticks; i++) engine.update(1f / 60f);
    }

    private static ChannelData ensureChannelData(StructureControlImpl ctrl) {
        return ctrl.findFirstDataOfClassOrPut(ChannelData.class, DefaultImpl.CHANNEL_BUS,
            _ -> new ChannelData("Pub-Sub channels", DefaultImpl.CHANNEL_BUS));
    }

    @Test
    void routingSettingsEvaluatesAllPredicatesInAndAndOrModes() {
        var node = build(StructureType.DATABASE, 65, 64, "Store locally");
        var settings = new RoutingSettings();
        settings.predicates().add(PacketRoutingPredicate.byResourceType(WIRE));
        settings.predicates().add(PacketRoutingPredicate.byResourceType(RAW_TRAFFIC));

        var rawToken = tokens.createToken(RAW_TRAFFIC, node.id(), 5);
        var scrapToken = tokens.createToken(HARDWARE_SCRAP, node.id(), 5);

        settings.packetsMustMatchFully(false);
        assertEquals(RoutingType.ROUTE, settings.routingTypeFor(rawToken, node));
        assertEquals(RoutingType.SKIP, settings.routingTypeFor(scrapToken, node));

        settings.packetsMustMatchFully(true);
        assertEquals(RoutingType.SKIP, settings.routingTypeFor(rawToken, node));

        settings.predicates().clear();
        settings.predicates().add(PacketRoutingPredicate.allPackets());
        settings.predicates().add(PacketRoutingPredicate.byResourceType(RAW_TRAFFIC));
        assertEquals(RoutingType.ROUTE, settings.routingTypeFor(rawToken, node));
        assertEquals(RoutingType.SKIP, settings.routingTypeFor(scrapToken, node));
    }

    @Test
    void fairDemandBalancesProportionallyByConsumptionRateWithoutStarvation() {
        var publisher = build(StructureType.DATABASE, 65, 64, "Pub-Sub bus (UseRouter)");
        var relay = build(StructureType.TRANSMITTER, 66, 64, "Store locally");
        var slowProc = build(StructureType.PROCESSOR, 67, 64, "Store locally");
        var fastProc = build(StructureType.PROCESSOR, 67, 65, "Store locally");

        connectNodes(publisher, relay);
        connectNodes(relay, slowProc);
        connectNodes(relay, fastProc);

        // Configure both processors on the same recipe; upgrade fastProc so its consumption rate is higher.
        var slowComp = ResourceProcessorComponent.mapper.get(slowProc.entity);
        var fastComp = ResourceProcessorComponent.mapper.get(fastProc.entity);
        slowComp.setResourceConversion(ResourceConversion.PARSE_RAW_TRAFFIC);
        fastComp.setResourceConversion(ResourceConversion.PARSE_RAW_TRAFFIC);
        fastComp.setLevel(ProcessorLevel.LEVEL_3);

        var inputType = slowComp.conversionInputs.keySet().iterator().next();
        double slowRate = ResourceData.rateOf(slowProc, inputType);
        double fastRate = ResourceData.rateOf(fastProc, inputType);
        assertTrue(fastRate > slowRate && slowRate > 0.0,
            "Expected fastRate > slowRate > 0, got fast=" + fastRate + " slow=" + slowRate);

        // Give both ample stock limit so FairDemand decides purely by rate + runway + recency.
        slowProc.findFirstDataOfClass(NumberData.class, DefaultImpl.STOCK_LIMIT).setValue(500);
        fastProc.findFirstDataOfClass(NumberData.class, DefaultImpl.STOCK_LIMIT).setValue(500);

        ensureChannelData(publisher).addPublishChannel("ore");
        ensureChannelData(slowProc).addSubscribeChannel("ore");
        ensureChannelData(fastProc).addSubscribeChannel("ore");

        // Disable processors so we can observe exact received inventory amounts without burning stock.
        slowComp.resourceProcessingUnit.disable();
        fastComp.resourceProcessingUnit.disable();
        // Re-enable control units via BooleanData? Wait: disable() disables isEnabled(). Keep enabled & check deliveries via direct batches.
        slowComp.resourceProcessingUnit.enable();
        fastComp.resourceProcessingUnit.enable();

        // Feed 12 small deliveries of 2 units each with enough ticks between them for delivery (no single batch completes recipe? Wait: just compare total delivered + consumed).
        // Better yet: track via a tiny observer handler on both processors before stock lands.
        long[] slowReceived = {0};
        long[] fastReceived = {0};
        slowProc.addPacketHandler((ctrl, pkt, src, flags) -> {
            if (pkt instanceof com.mixfa.freq_wars.api.model.ResourceToken rt && rt.resourceType() == inputType) {
                slowReceived[0] += rt.amount();
            }
            return com.mixfa.freq_wars.api.network.PacketReceivedResult.SKIPPED;
        });
        fastProc.addPacketHandler((ctrl, pkt, src, flags) -> {
            if (pkt instanceof com.mixfa.freq_wars.api.model.ResourceToken rt && rt.resourceType() == inputType) {
                fastReceived[0] += rt.amount();
            }
            return com.mixfa.freq_wars.api.network.PacketReceivedResult.SKIPPED;
        });

        for (int i = 0; i < 12; i++) {
            inventory.sendOrThrow(inputType, 2, publisher.entity);
            tick(10);
        }
        tick(40);

        assertEquals(24L, slowReceived[0] + fastReceived[0]);
        assertTrue(fastReceived[0] > slowReceived[0],
            "Higher-rate processor should receive more: fast=" + fastReceived[0] + ", slow=" + slowReceived[0]);
        assertTrue(slowReceived[0] >= 4L,
            "Lower-rate processor should not starve: slow=" + slowReceived[0]);
    }

    @Test
    void priorityTiersAndBufferNodePreventLoopsAndFeedHigherPriority() {
        var publisher = build(StructureType.DATABASE, 65, 64, "Pub-Sub bus (UseRouter)");
        var relay = build(StructureType.TRANSMITTER, 66, 64, "Store locally");
        var highConsumer = build(StructureType.DATABASE, 67, 64, "Store locally");
        var buffer = build(StructureType.DATABASE, 67, 65, "Pub-Sub bus (UseRouter)");
        var overflow = build(StructureType.DATABASE, 67, 66, "Store locally");

        connectNodes(publisher, relay);
        connectNodes(relay, highConsumer);
        connectNodes(relay, buffer);
        connectNodes(relay, overflow);

        ensureChannelData(publisher).addPublishChannel("metal");

        // High priority requester (limit 10)
        var highBus = ensureChannelData(highConsumer);
        highBus.addSubscribeChannel("metal");
        highBus.setPriority(50);
        highConsumer.data().add(new ResourceData("Request", DefaultImpl.RECIPE_INPUTS, java.util.Set.of(WIRE)));
        highConsumer.data().add(new NumberData("Limit", DefaultImpl.STOCK_LIMIT, 10));

        // Buffer: subscribes AND publishes on "metal" at priority 10, limit 20
        var bufferBus = ensureChannelData(buffer);
        bufferBus.addSubscribeChannel("metal");
        bufferBus.addPublishChannel("metal");
        bufferBus.setPriority(10);
        // Buffer uses AllPackets so it can forward stored metal to higher-priority nodes
        var bufferRouting = buffer.findFirstDataOfClass(RoutingData.class).getRoutingSettings();
        bufferRouting.predicates().clear();
        bufferRouting.predicates().add(PacketRoutingPredicate.allPackets());
        buffer.data().add(new ResourceData("Buffer stock", DefaultImpl.RECIPE_INPUTS, java.util.Set.of(WIRE)));
        buffer.data().add(new NumberData("Limit", DefaultImpl.STOCK_LIMIT, 20));

        // Overflow storage at priority -10 (no ResourceData -> accepts any surplus)
        var overflowBus = ensureChannelData(overflow);
        overflowBus.addSubscribeChannel("metal");
        overflowBus.setPriority(-10);

        // First shipment of 25: 10 goes to High (prio 50), 15 goes to Buffer (prio 10), 0 to Overflow (-10).
        inventory.sendOrThrow(WIRE, 25, publisher.entity);
        tick(60);

        assertEquals(10L, highConsumer.resources().getOrDefault(WIRE, 0L));
        assertEquals(15L, buffer.resources().getOrDefault(WIRE, 0L));
        assertEquals(0L, overflow.resources().getOrDefault(WIRE, 0L));

        // Second shipment of 20: Buffer tops up by 5 (to 20), remaining 15 spills to Overflow (-10).
        inventory.sendOrThrow(WIRE, 20, publisher.entity);
        tick(60);

        assertEquals(10L, highConsumer.resources().getOrDefault(WIRE, 0L));
        assertEquals(20L, buffer.resources().getOrDefault(WIRE, 0L));
        assertEquals(15L, overflow.resources().getOrDefault(WIRE, 0L));

        // Now High consumes all 10 WIRE; Buffer must automatically refill High (prio 50 > 10) without dumping to Overflow (-10).
        var taken = highConsumer.obtainToken(WIRE, 10);
        taken.consume();
        tick(60);

        assertEquals(10L, highConsumer.resources().getOrDefault(WIRE, 0L));
        assertEquals(10L, buffer.resources().getOrDefault(WIRE, 0L));
        assertEquals(15L, overflow.resources().getOrDefault(WIRE, 0L));
    }

    @Test
    void multipleUnlinkedPublishersAndLinkedSubscribersCoordinateRecency() {
        var pub1 = build(StructureType.DATABASE, 65, 64, "Pub-Sub bus (UseRouter)");
        var pub2 = build(StructureType.DATABASE, 65, 65, "Pub-Sub bus (UseRouter)");
        var relay = build(StructureType.TRANSMITTER, 66, 64, "Store locally");
        var subA = build(StructureType.DATABASE, 67, 64, "Store locally");
        var subB = build(StructureType.DATABASE, 67, 65, "Store locally");

        connectNodes(pub1, relay);
        connectNodes(pub2, relay);
        connectNodes(relay, subA);
        connectNodes(relay, subB);

        ensureChannelData(pub1).addPublishChannel("shared");
        ensureChannelData(pub2).addPublishChannel("shared");

        ensureChannelData(subA).addSubscribeChannel("shared");
        subA.data().add(new ResourceData("Req", DefaultImpl.RECIPE_INPUTS, java.util.Set.of(RAW_TRAFFIC)));
        subA.data().add(new NumberData("Limit", DefaultImpl.STOCK_LIMIT, 100));

        // Link subB to subA so both share the exact same ChannelData instance!
        assertTrue(subB.shareSettingsFrom(subA));
        assertSame(subA.findFirstDataOfClass(ChannelData.class), subB.findFirstDataOfClass(ChannelData.class));

        // Publisher 1 sends 5 -> goes to one subscriber (say subA).
        inventory.sendOrThrow(RAW_TRAFFIC, 5, pub1.entity);
        tick(1);
        // Publisher 2 immediately sends 5 while first packet is in flight -> shared DispatchHistory + incomingAmount routes to the OTHER subscriber!
        inventory.sendOrThrow(RAW_TRAFFIC, 5, pub2.entity);
        tick(60);

        assertEquals(5L, subA.resources().getOrDefault(RAW_TRAFFIC, 0L));
        assertEquals(5L, subB.resources().getOrDefault(RAW_TRAFFIC, 0L));
    }

    @Test
    void pubSubBroadcastsRadarEventsAcrossTransmitterToSubscribedJammersOnly() {
        var radar = build(StructureType.RADAR, 65, 64, "Pub-Sub bus (UseRouter)");
        var relay = build(StructureType.TRANSMITTER, 66, 64, "Store locally");
        var jammerSubscribed = buildFirst(StructureType.JAMMER, 67, 64);
        var jammerOther = buildFirst(StructureType.JAMMER, 67, 65);

        connectNodes(radar, relay);
        connectNodes(relay, jammerSubscribed);
        connectNodes(relay, jammerOther);

        ensureChannelData(radar).addPublishChannel("defense-north");
        ensureChannelData(jammerSubscribed).addSubscribeChannel("defense-north");
        ensureChannelData(jammerOther).addSubscribeChannel("defense-south");

        record TestRadarTarget(float posX, float posY, float distance) implements RadarTarget {}
        var subJammerCmp = JammerComponent.mapper.get(jammerSubscribed.entity);
        var otherJammerCmp = JammerComponent.mapper.get(jammerOther.entity);
        subJammerCmp.angle = -999f;
        otherJammerCmp.angle = -999f;

        var target = new TestRadarTarget(1234f, 5678f, 100f);
        radar.receive(radar, new RadarEvent.TargetsEvent(List.of(target)), 0);
        tick(60);

        assertNotEquals(-999f, subJammerCmp.angle);
        assertEquals(-999f, otherJammerCmp.angle);
    }

    @Test
    void pubSubChannelDataAndSelectorsSurviveSaveAndRecover(@TempDir Path dir) {
        var saves = new SerializationSystem(entities, tokens, notifications, new Kryo(new MapReferenceResolver()), map, storage);
        engine.addSystem(saves);

        var publisher = build(StructureType.DATABASE, 65, 64, "Pub-Sub bus (UseRouter)");
        var subscriber = build(StructureType.DATABASE, 66, 64, "Store locally");
        connectNodes(publisher, subscriber);

        var pubBus = ensureChannelData(publisher);
        pubBus.addPublishChannel("iron");
        var subBus = ensureChannelData(subscriber);
        subBus.addSubscribeChannel("iron");
        subBus.setPriority(25);
        subscriber.data().add(new ResourceData("Req", DefaultImpl.RECIPE_INPUTS, java.util.Set.of(HARDWARE_SCRAP)));
        subscriber.data().add(new NumberData("Limit", DefaultImpl.STOCK_LIMIT, 50));

        // Also test ByChannel selector persistence on a second node.
        var byChannelNode = build(StructureType.DATABASE, 65, 65, "UseRouter (node routing settings)");
        var byChSettings = byChannelNode.findFirstDataOfClass(RoutingData.class).getRoutingSettings();
        byChSettings.predicates().add(PacketRoutingPredicate.notLocallyRequested());
        byChSettings.targetSelectors().add(RoutingTargetSelector.byChannel("iron"));
        byChSettings.targetsMustMatchFully(true);

        String file = dir.resolve("pubsub").toString();
        assertTrue(saves.saveGameTo(file));
        assertTrue(saves.recover(file));

        var recoveredPub = node(65, 64);
        var recoveredSub = node(66, 64);
        var recoveredByCh = node(65, 65);

        assertEquals(java.util.Set.of("iron"), recoveredPub.findFirstDataOfClass(ChannelData.class).getPublishChannels());
        assertEquals(java.util.Set.of("iron"), recoveredSub.findFirstDataOfClass(ChannelData.class).getSubscribeChannels());
        assertEquals(25, recoveredSub.findFirstDataOfClass(ChannelData.class).getPriority());
        assertTrue(recoveredByCh.findFirstDataOfClass(RoutingData.class).getRoutingSettings().targetsMustMatchFully());
        assertTrue(recoveredByCh.findFirstDataOfClass(RoutingData.class).getRoutingSettings().targetSelectors().stream()
            .anyMatch(s -> s instanceof RoutingTargetSelector.ByChannel bc && bc.channels().contains("iron")));
        assertTrue(recoveredPub.findFirstDataOfClass(RoutingData.class).getRoutingSettings().observers().stream()
            .anyMatch(RoutingObserver.RecordDispatch.class::isInstance));

        // Custom RoutingObserver in RoutingSettings receives callback when UseRouter dispatches a packet.
        int[] observedCount = {0};
        recoveredPub.findFirstDataOfClass(RoutingData.class).getRoutingSettings().observers()
            .add((src, dst, pkt) -> observedCount[0]++);

        // Verify transient DispatchHistory safely re-initializes and routes after load.
        inventory.sendOrThrow(HARDWARE_SCRAP, 12, recoveredPub.entity);
        tick(60);
        assertEquals(12L, recoveredSub.resources().getOrDefault(HARDWARE_SCRAP, 0L));
        assertEquals(1, observedCount[0]);
    }

    @Test
    void emptyTargetSelectorsWithMatchAllDoesNotRouteAnywhere() {
        var source = build(StructureType.DATABASE, 65, 64, "UseRouter (node routing settings)");
        var neighbor = build(StructureType.DATABASE, 66, 64, "Store locally");
        connectNodes(source, neighbor);

        var settings = source.findFirstDataOfClass(RoutingData.class).getRoutingSettings();
        settings.predicates().add(PacketRoutingPredicate.allPackets());
        settings.targetsMustMatchFully(true);
        assertTrue(settings.targetSelectors().isEmpty());
        assertFalse(RoutingTargetSelector.all(List.of()).test(source, neighbor, tokens.createToken(WIRE, source.id(), 1)));

        inventory.sendOrThrow(WIRE, 10, source.entity);
        tick(60);

        assertEquals(10L, source.resources().getOrDefault(WIRE, 0L));
        assertEquals(0L, neighbor.resources().getOrDefault(WIRE, 0L));
    }

    @Test
    void useRouterSkipsWhenDisabledAndUnwrapsBrokenMidRouteToken() {
        var source = build(StructureType.DATABASE, 65, 64, "Pub-Sub bus (UseRouter)");
        var relay = build(StructureType.DATABASE, 66, 64, "Pub-Sub bus (UseRouter)");
        var brokenDest = build(StructureType.DATABASE, 67, 64, "Store locally");
        var fallbackDest = build(StructureType.DATABASE, 66, 65, "Store locally");

        connectNodes(source, relay);
        connectNodes(relay, brokenDest);
        connectNodes(relay, fallbackDest);

        ensureChannelData(source).addPublishChannel("iron");
        ensureChannelData(relay).addPublishChannel("iron");
        ensureChannelData(brokenDest).addSubscribeChannel("iron");
        ensureChannelData(brokenDest).setPriority(50);
        ensureChannelData(fallbackDest).addSubscribeChannel("iron");
        ensureChannelData(fallbackDest).setPriority(10);

        // Disabled source must NOT route packets.
        var enabledFlag = source.findFirstDataOfClass(BooleanData.class, d -> d.name().equals("Enabled"));
        enabledFlag.setValue(false);
        inventory.sendOrThrow(WIRE, 5, source.entity);
        tick(30);
        assertEquals(5L, source.resources().getOrDefault(WIRE, 0L));
        assertEquals(0L, brokenDest.resources().getOrDefault(WIRE, 0L));

        // Re-enable source so it queues a routed packet to brokenDest (prio 50) via relay,
        // then disconnect relay -> brokenDest while in flight so relay must re-route to fallbackDest without double-wrapping!
        enabledFlag.setValue(true);
        tick(5);
        disconnectNodes(relay, brokenDest);
        tick(60);

        assertEquals(0L, brokenDest.resources().getOrDefault(WIRE, 0L));
        assertEquals(5L, fallbackDest.resources().getOrDefault(WIRE, 0L));
    }

    @Test
    void byChannelPreventsBufferPingPongAndUseRouterCapsToTargetFreeSpace() {
        var bufA = build(StructureType.DATABASE, 65, 64, "UseRouter (node routing settings)");
        var bufB = build(StructureType.DATABASE, 66, 64, "UseRouter (node routing settings)");
        connectNodes(bufA, bufB);

        ensureChannelData(bufA).addSubscribeChannel("loop");
        ensureChannelData(bufA).setPriority(10);
        ensureChannelData(bufB).addSubscribeChannel("loop");
        ensureChannelData(bufB).setPriority(10);

        var settingsA = bufA.findFirstDataOfClass(RoutingData.class).getRoutingSettings();
        settingsA.predicates().add(PacketRoutingPredicate.allPackets());
        settingsA.targetSelectors().add(RoutingTargetSelector.byChannel("loop"));
        var settingsB = bufB.findFirstDataOfClass(RoutingData.class).getRoutingSettings();
        settingsB.predicates().add(PacketRoutingPredicate.allPackets());
        settingsB.targetSelectors().add(RoutingTargetSelector.byChannel("loop"));

        // Equal priority buffers must NOT bounce packets via ByChannel.
        inventory.sendOrThrow(WIRE, 10, bufA.entity);
        tick(40);
        assertEquals(10L, bufA.resources().getOrDefault(WIRE, 0L));
        assertEquals(0L, bufB.resources().getOrDefault(WIRE, 0L));

        // Raise bufB priority above bufA and nearly fill bufB to its inventoryLimit so UseRouter must cap without overflowing!
        ensureChannelData(bufB).setPriority(20);
        long limitB = bufB.structureComponent().inventoryLimit;
        inventory.putOrThrow(HARDWARE_SCRAP, limitB - 4, bufB.entity);
        tick(60);

        assertEquals(4L, bufB.resources().getOrDefault(WIRE, 0L));
        assertEquals(6L, bufA.resources().getOrDefault(WIRE, 0L));
    }

    @Test
    void useRouterRespectsBatchMinimumShipmentSize() {
        var source = build(StructureType.DATABASE, 65, 64, "Pub-Sub bus (UseRouter)");
        var dest = build(StructureType.DATABASE, 66, 64, "Store locally");
        connectNodes(source, dest);

        ensureChannelData(source).addPublishChannel("ore");
        ensureChannelData(dest).addSubscribeChannel("ore");
        source.data().add(new NumberData("Batch", DefaultImpl.BATCH, 10));

        // Below batch threshold: stays buffered in source.
        inventory.sendOrThrow(RAW_TRAFFIC, 4, source.entity);
        tick(30);
        assertEquals(4L, source.resources().getOrDefault(RAW_TRAFFIC, 0L));
        assertEquals(0L, dest.resources().getOrDefault(RAW_TRAFFIC, 0L));

        // Crossing batch threshold (4 + 6 = 10): merges stored and ships full 10!
        inventory.sendOrThrow(RAW_TRAFFIC, 6, source.entity);
        tick(60);
        assertEquals(0L, source.resources().getOrDefault(RAW_TRAFFIC, 0L));
        assertEquals(10L, dest.resources().getOrDefault(RAW_TRAFFIC, 0L));
    }

    @Test
    void networkModelKeepsSendingAcrossTotalTimeWraparound() {
        var source = build(StructureType.DATABASE, 65, 64, "Pub-Sub bus (UseRouter)");
        var dest = build(StructureType.DATABASE, 66, 64, "Store locally");
        connectNodes(source, dest);
        ensureChannelData(source).addPublishChannel("wrap");
        ensureChannelData(dest).addSubscribeChannel("wrap");

        // Advance totalTime close to 1000s, send one packet so nodeLastSendTime ~ 999.9s, then cross 1000s wraparound.
        network.processLogic(999.5f);
        inventory.sendOrThrow(WIRE, 3, source.entity);
        tick(20);
        assertEquals(3L, dest.resources().getOrDefault(WIRE, 0L));

        // Cross 1000f wraparound boundary.
        network.processLogic(1.0f);
        inventory.sendOrThrow(WIRE, 4, source.entity);
        tick(20);
        assertEquals(7L, dest.resources().getOrDefault(WIRE, 0L));
    }

    @Test
    void sharedFactoryBusChannelFeedsDownstreamProcessorsAtEqualPriority() {
        var source = build(StructureType.DATABASE, 65, 64, "Pub-Sub bus (UseRouter)");
        var plates = build(StructureType.PROCESSOR, 66, 64, "Pub-Sub bus (UseRouter)");
        var wires = build(StructureType.PROCESSOR, 66, 65, "Pub-Sub bus (UseRouter)");
        var coils = build(StructureType.PROCESSOR, 67, 64, "Pub-Sub bus (UseRouter)");
        var storageOut = build(StructureType.DATABASE, 68, 64, "Store locally");

        connectNodes(source, plates);
        connectNodes(source, wires);
        connectNodes(plates, coils);
        connectNodes(wires, coils);
        connectNodes(coils, storageOut);

        ResourceProcessorComponent.mapper.get(plates.entity).setResourceConversion(ResourceConversion.PRESS_PLATES);
        ResourceProcessorComponent.mapper.get(wires.entity).setResourceConversion(ResourceConversion.DRAW_WIRE);
        ResourceProcessorComponent.mapper.get(coils.entity).setResourceConversion(ResourceConversion.WIND_COIL);

        ensureChannelData(source).addPublishChannel("fk1");
        for (var proc : List.of(plates, wires, coils)) {
            var bus = ensureChannelData(proc);
            bus.addSubscribeChannel("fk1");
            bus.addPublishChannel("fk1");
        }
        var outBus = ensureChannelData(storageOut);
        outBus.addSubscribeChannel("fk1");
        storageOut.data().add(new ResourceData("Store coils", DefaultImpl.RECIPE_INPUTS, java.util.Set.of(COIL)));

        inventory.sendOrThrow(HARDWARE_SCRAP, 30, source.entity);
        tick(5);
        inventory.sendOrThrow(HARDWARE_SCRAP, 30, source.entity);
        tick(300);

        assertTrue(storageOut.resources().getOrDefault(COIL, 0L) >= 2L,
            "Expected COIL produced and delivered over shared channel fk1, got: " + storageOut.resources());
    }
}
