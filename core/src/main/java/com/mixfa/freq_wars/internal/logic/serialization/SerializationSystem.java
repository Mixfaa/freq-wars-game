package com.mixfa.freq_wars.internal.logic.serialization;

import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.LogComponent;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.industry.PowerSystem;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.badlogic.ashley.core.*;
import com.mixfa.freq_wars.internal.logic.project.AscensionSystem;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.serializers.DefaultSerializers.EnumSerializer;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryo.util.DefaultInstantiatorStrategy;
import com.esotericsoftware.kryo.util.MapReferenceResolver;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.ResourceConversion;
import com.mixfa.freq_wars.api.enumeration.ProcessingModule;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.enemy.EnemySystem;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.component.TextureComponent;
import com.mixfa.freq_wars.internal.logic.industry.PowerComponent;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.resource.ResourceTokenImpl;
import com.mixfa.freq_wars.internal.logic.serialization.serializer.*;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.events.NotificationSink;
import com.mixfa.freq_wars.internal.logic.wire.model.LinkRoutes;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.extern.slf4j.Slf4j;
import org.objenesis.strategy.StdInstantiatorStrategy;

import java.io.FileInputStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

@Slf4j
public class SerializationSystem extends EntitySystem {
    // Older saves have a non-negative entity count immediately after cloud storage.
    private static final int INDUSTRY = -4;
    private static final int ASCENSION = -3;
    private static final int SHARED_COMPONENTS = -1;
    // New saves serialize StructureSettings as ref-aware objects so linked nodes stay linked after load.
    private static final int SETTINGS_REFERENCE_FORMAT = -5;
    // Directed ports format stores PortDirection alongside each serialized port.
    private static final int DIRECTED_PORTS_FORMAT = -6;
    private static final int EMISSION_WAVES = -7;
    private static final int LINK_ROUTES = -8;
    private enum LegacyStock { REMOVED }
    // A positive ID sequence followed the seed in saves before consumables.
    private static final int CONSUMABLE_FORMAT = -2;
    private boolean legacyResources;
    private boolean readingCoreStock;
    private final NotificationSink notifications;
    private final Kryo kryo;
    private final StructureControlSerializer structureControlSerializer;
    private final SerializationSupport pending = new SerializationSupport();
    private final EntityFactory factory;
    private final MapSystem mapSystem;
    private final CloudStorageSystem cloudStorageSystem;

    public SerializationSystem(EntityFactory factory, TokenTable tokens, NotificationSink notifications,
                               CodeExecutionSystem codeExecutionSystem, MapSystem mapSystem, CloudStorageSystem cloudStorageSystem) {
        this(factory, tokens, notifications, new Kryo(codeExecutionSystem.resolver(), new MapReferenceResolver()), mapSystem, cloudStorageSystem);
        kryo.setClassLoader(codeExecutionSystem.classLoader());
    }

    SerializationSystem(EntityFactory factory, TokenTable tokens, NotificationSink notifications,
                        Kryo kryo, MapSystem mapSystem, CloudStorageSystem cloudStorageSystem) {
        this.notifications = notifications;
        this.kryo = kryo;
        this.factory = factory;
        this.mapSystem = mapSystem;
        this.cloudStorageSystem = cloudStorageSystem;
        kryo.setInstantiatorStrategy(new DefaultInstantiatorStrategy(new StdInstantiatorStrategy()));
        kryo.setReferences(true);
        kryo.setAutoReset(true);
        kryo.setRegistrationRequired(false);
        kryo.setWarnUnregisteredClasses(true);

        Utils.registerKryoSerializers(kryo);
        // Kryo writes enum ordinals plus one. Earlier games started with stock of every material.
        kryo.addDefaultSerializer(ResourceType.class, new EnumSerializer(ResourceType.class) {
            @Override
            public Enum read(Kryo kryo, Input input, Class<? extends Enum> type) {
                int code = input.readVarInt(true);
                if (code == 0) return null;
                if (legacyResources && ((code >= 6 && code <= 9) || (code >= 14 && code <= 22))) {
                    if (readingCoreStock) return LegacyStock.REMOVED;
                    throw new IllegalArgumentException("Save uses a removed resource outside core storage");
                }
                if (code > 0 && code <= ResourceType.VALUES.length) return ResourceType.VALUES[code - 1];
                throw new IllegalArgumentException("Save references an unsupported resource at index " + (code - 1));
            }
        });

        kryo.addDefaultSerializer(ProcessingModule.class, new EnumSerializer(ProcessingModule.class) {
            @Override
            public Enum read(Kryo kryo, Input input, Class<? extends Enum> type) {
                if (!legacyResources) return super.read(kryo, input, type);
                return switch (input.readVarInt(true)) {
                    case 0 -> null;
                    case 1, 2 -> ProcessingModule.BASIC_SYNTHESIS_MODULE;
                    case 3 -> ProcessingModule.ADVANCED_LOGIC_MODULE;
                    case 4 -> ProcessingModule.QUANTUM_DECRYPTOR_MODULE;
                    default -> throw new IllegalArgumentException("Unknown legacy processor module");
                };
            }
        });
        kryo.addDefaultSerializer(ResourceConversion.class, new EnumSerializer(ResourceConversion.class) {
            @Override
            public Enum read(Kryo kryo, Input input, Class<? extends Enum> type) {
                var recipe = (ResourceConversion) super.read(kryo, input, type);
                if (legacyResources && recipe != null && recipe.ordinal() < 4)
                    throw new IllegalArgumentException("Save uses a removed processor recipe");
                return recipe;
            }
        });
        kryo.addDefaultSerializer(ResourceTokenImpl.class, new TokenSerializer(tokens));
        structureControlSerializer = new StructureControlSerializer(pending);
        kryo.addDefaultSerializer(Entity.class, new EntitySerializer(pending));
        kryo.addDefaultSerializer(TextureComponent.class, new TextureSerializer());
        kryo.addDefaultSerializer(StructureComponent.class, new StructureComponentSerializer());
        kryo.addDefaultSerializer(StructureControlImpl.class, structureControlSerializer);
        kryo.addDefaultSerializer(ResourceConsumerComponent.class, new ResourceConsumerCompSerializer(pending));
        kryo.addDefaultSerializer(GameEvent.Burned.class, new Serializer<GameEvent.Burned>() {
            @Override
            public void write(Kryo kryo, Output output, GameEvent.Burned object) {
                kryo.writeObject(output, object.amount());
                kryo.writeObjectOrNull(output, object.resource(), ResourceType.class);
            }

            @Override
            public GameEvent.Burned read(Kryo kryo, Input input, Class<? extends GameEvent.Burned> type) {
                long amount = kryo.readObject(input, long.class);
                var resource = kryo.readObjectOrNull(input, ResourceType.class);
                return new GameEvent.Burned(resource, amount);
            }
        });
    }

    @Override
    public void addedToEngine(Engine engine) {
        pending.init(engine);
        super.addedToEngine(engine);
    }

    public boolean saveGameTo(String filepath) {
        var entities = Arrays.stream(getEngine().getEntities().toArray(Entity.class))
                .filter(Flags::isSerializable)
                .toList();

        try {
            SaveFiles.write(Path.of(filepath), stream -> {
                try (var output = new Output(stream)) {
                    output.writeInt(mapSystem.getWorldMapComponent().seed);
                    output.writeInt(DIRECTED_PORTS_FORMAT);
                    output.writeInt(factory.sequence());

                    var cloudStorageResources = new HashMap<>(cloudStorageSystem.resourcesUnsafe());
                    kryo.writeClassAndObject(output, cloudStorageResources);

                    var research = getEngine().getSystem(ResearchSystem.class);
                    if (research != null) {
                        output.writeInt(INDUSTRY);
                        research.write(output);
                        output.writeInt(getEngine().getSystem(PowerSystem.class).time());
                    }
                    var project = getEngine().getSystem(AscensionSystem.class);
                    if (project != null) {
                        output.writeInt(ASCENSION);
                        var progress = project.progress();
                        output.writeString(progress.phase().name());
                        output.writeInt(progress.ticks());
                    }
                    var enemies = getEngine().getSystem(EnemySystem.class);
                    if (enemies != null) {
                        output.writeInt(EMISSION_WAVES);
                        var waveState = enemies.waveState();
                        output.writeFloat(waveState.emissionLimit());
                        output.writeInt(waveState.waveNumber());
                        output.writeInt(waveState.pendingBursts());
                    }
                    var network = getEngine().getSystem(NetworkModel.class);
                    if (network != null && !network.linkRoutes().isEmpty()) {
                        output.writeInt(LINK_ROUTES);
                        var entries = network.linkRoutes().entries();
                        output.writeInt(entries.size());
                        for (var entry : entries.entrySet()) {
                            output.writeInt(entry.getKey().a());
                            output.writeInt(entry.getKey().b());
                            var bends = entry.getValue();
                            output.writeInt(bends.length);
                            for (int coord : bends) output.writeInt(coord);
                        }
                    }
                    output.writeInt(SHARED_COMPONENTS);
                    int coreId = 0;
                    for (var entity : getEngine().getEntities())
                        if (Flags.hasFlag(entity.flags, Flags.CLOUD_STORAGE)) coreId = Flags.extractId(entity.flags);
                    output.writeInt(coreId);
                    // Keep a single object graph for controls, handlers and their editable data.
                    kryo.setAutoReset(false);
                    output.writeInt(entities.size());
                    for (Entity entity : entities)
                        output.writeInt(Flags.clearFlag(entity.flags, Flags.DESERIALIZATION));

                    for (Entity entity : entities) {
                        output.writeInt(Flags.extractId(entity.flags)); // ID сущности
                        var components = entity.getComponents();
                        int count = 0;
                        for (var component : components)
                            if (!(component instanceof PowerComponent)) count++;
                        output.writeInt(count);
                        for (var component : components) {
                            if (component instanceof PowerComponent) continue;
                            kryo.writeObject(output, component.getClass().getName());
                            kryo.writeClassAndObject(output, component);
                        }
                    }
                }
            });
            return true;
        } catch (Exception e) {
            notifications.add("Game not saved", e.toString(), NotificationType.BAD);
            log.error("Failed to save game to {}", filepath, e);
            return false;
        } finally {
            kryo.reset();
            kryo.setAutoReset(true);
        }
    }

    public boolean recover(String filepath) {
        try (var input = new Input(new FileInputStream(filepath))) {
            int seed = input.readInt();
            int header = input.readInt();
            boolean directedPortsFormat = header == DIRECTED_PORTS_FORMAT;
            boolean sharedSettingsFormat = header == SETTINGS_REFERENCE_FORMAT || directedPortsFormat;
            structureControlSerializer.sharedSettingsFormat(sharedSettingsFormat);
            structureControlSerializer.directedPortsFormat(directedPortsFormat);
            legacyResources = header != CONSUMABLE_FORMAT && !sharedSettingsFormat;
            int idSequence = legacyResources ? header : input.readInt();
            if (idSequence < 1 || idSequence >= Flags.MAX_ID)
                throw new IllegalArgumentException("Invalid ID sequence");

            readingCoreStock = true;
            var stock = kryo.readClassAndObject(input);
            readingCoreStock = false;
            if (!(stock instanceof Map<?, ?> saved))
                throw new IllegalArgumentException("Missing storage");
            var resources = new HashMap<ResourceType, Long>();
            saved.forEach((key, value) -> {
                if (key == LegacyStock.REMOVED) return;
                if (!(key instanceof ResourceType resource) || !(value instanceof Long quantity))
                    throw new IllegalArgumentException("Invalid resource entry");
                resources.put(resource, quantity);
            });
            int count = input.readInt();
            ResearchSystem.State research = null;
            int daylight = 0;
            if (count == INDUSTRY) {
                if (getEngine().getSystem(ResearchSystem.class) == null || getEngine().getSystem(PowerSystem.class) == null)
                    throw new IllegalArgumentException("Missing industry systems");
                research = ResearchSystem.read(input);
                daylight = input.readInt();
                if (daylight < 0 || daylight >= PowerSystem.PERIOD) throw new IllegalArgumentException("Invalid solar clock");
                count = input.readInt();
            }
            var project = getEngine().getSystem(AscensionSystem.class);
            AscensionSystem.Progress progress = null;
            if (count == ASCENSION) {
                if (project == null) throw new IllegalArgumentException("Missing project system");
                progress = new AscensionSystem.Progress(AscensionSystem.Phase.valueOf(input.readString()), input.readInt());
                count = input.readInt();
            }
            var enemies = getEngine().getSystem(EnemySystem.class);
            EnemySystem.WaveState waveState = null;
            if (count == EMISSION_WAVES) {
                if (enemies == null) throw new IllegalArgumentException("Missing enemy system");
                waveState = new EnemySystem.WaveState(input.readFloat(), input.readInt(), input.readInt());
                count = input.readInt();
            }
            Map<LinkRoutes.LinkKey, int[]> savedLinkRoutes = null;
            if (count == LINK_ROUTES) {
                int routeCount = input.readInt();
                if (routeCount < 0 || routeCount > 100_000)
                    throw new IllegalArgumentException("Invalid link route count");
                savedLinkRoutes = new HashMap<>(routeCount);
                for (int i = 0; i < routeCount; i++) {
                    int idA = input.readInt();
                    int idB = input.readInt();
                    int len = input.readInt();
                    if (len < 0 || (len & 1) != 0 || len > 1024)
                        throw new IllegalArgumentException("Invalid link route bends");
                    int[] bends = new int[len];
                    for (int j = 0; j < len; j++) bends[j] = input.readInt();
                    savedLinkRoutes.put(LinkRoutes.LinkKey.of(idA, idB), bends);
                }
                count = input.readInt();
            }
            int coreId = 0;
            if (count == SHARED_COMPONENTS) {
                coreId = input.readInt();
                if (coreId < 0 || coreId > idSequence)
                    throw new IllegalArgumentException("Invalid core ID");
                count = input.readInt();
                kryo.setAutoReset(false);
            }
            readEntities(input, idSequence, count, coreId);

            // Keep the current world intact until all entity references have resolved.
            getEngine().removeAllEntities();
            factory.recover(idSequence);
            for (var system : getEngine().getSystems()) {
                // Port selections and resource shares refer to the saved core ID.
                if (system == cloudStorageSystem && coreId != 0)
                    cloudStorageSystem.initializeCore(coreId);
                else if (system instanceof InitializableSystem initializable)
                    initializable.initialize(seed);
            }
            var storage = cloudStorageSystem.resourcesUnsafe();
            storage.clear();
            storage.putAll(resources);
            if (research != null) {
                getEngine().getSystem(ResearchSystem.class).restore(research);
                getEngine().getSystem(PowerSystem.class).restore(daylight);
            }
            if (progress != null) project.restore(progress);
            if (waveState != null) enemies.restore(waveState);
            pending.addEntitiesToEngine(cloudStorageSystem);
            var lab = getEngine().getSystem(ResearchSystem.class);
            if (research == null && lab != null) {
                if (progress != null && progress.phase() != AscensionSystem.Phase.FRAME)
                    lab.grandfather(Technology.ASCENSION);
                for (var entity : getEngine().getEntities()) {
                    var cpu = ResourceProcessorComponent.mapper.get(entity);
                    if (cpu != null) lab.grandfather(Technology.required(cpu.processingModule));
                }
            }
            restoreTileOccupants();
            var network = getEngine().getSystem(NetworkModel.class);
            if (network != null) network.linkRoutes().restore(savedLinkRoutes);
            return true;
        } catch (Exception e) {
            notifications.add("Save not loaded", e.toString(), NotificationType.BAD);
            log.error("Failed to recover game from {}", filepath, e);
            return false;
        } finally {
            readingCoreStock = false;
            pending.clearPendingEntities();
            structureControlSerializer.sharedSettingsFormat(false);
            structureControlSerializer.directedPortsFormat(false);
            kryo.reset();
            kryo.setAutoReset(true);
        }
    }

    private void readEntities(Input input, int idSequence, int count, int coreId) {
        if (count < 0 || count > idSequence)
            throw new IllegalArgumentException("Invalid entity count");

        for (int i = 0; i < count; i++) {
            var entity = new Entity().add(new LogComponent());
            entity.flags = Flags.setFlag(input.readInt(), Flags.DESERIALIZATION);
            if (!Flags.isSerializable(entity) || Flags.extractId(entity.flags) > idSequence
                    || Flags.extractId(entity.flags) == coreId)
                throw new IllegalArgumentException("Invalid entity flags");
            pending.addEntity(entity);
        }

        var seen = new HashSet<Integer>();
        for (int i = 0; i < count; i++) {
            int id = input.readInt();
            if (!seen.add(id)) throw new IllegalArgumentException("Repeated entity data " + id);
            var entity = pending.findById(id);
            int components = input.readInt();
            if (components < 0) throw new IllegalArgumentException("Invalid component count");
            for (int j = 0; j < components; j++) {
                String name = kryo.readObject(input, String.class);
                var component = (Component) kryo.readClassAndObject(input);
                if (!component.getClass().getName().equals(name))
                    throw new IllegalArgumentException("Unexpected component for " + name);
                if (!(component instanceof TextureComponent)) entity.add(component);
            }
            var built = StructureComponent.mapper.get(entity);
            if (built != null) StructureDefinition.of(built.type).attachCapabilities(entity);
            var consumer = ResourceConsumerComponent.mapper.get(entity);
            if (legacyResources && consumer != null) {
                var structure = StructureComponent.mapper.get(entity);
                consumer.resources.clear();
                consumer.resources.putAll(ResourceConsumerComponent.operatingInputs.get(structure.type));
            }
            var pos = PositionComponent.mapper.get(entity);
            if (pos != null && pos.positionType == PositionType.STATIC &&
                    (pos.tilePosX() < 0 || pos.tilePosX() >= GameConstants.WORLD_WIDTH ||
                     pos.tilePosY() < 0 || pos.tilePosY() >= GameConstants.WORLD_HEIGHT))
                throw new IllegalArgumentException("Entity outside world " + id);
        }
    }

    private void restoreTileOccupants() {
        var wm = mapSystem.getWorldMap();
        for (Entity entity : getEngine().getEntities()) {
            if (!Flags.isSerializable(entity)) continue;

            var positionCmp = PositionComponent.mapper.get(entity);
            if (positionCmp == null || positionCmp.positionType != PositionType.STATIC) continue;

            var tile = wm[positionCmp.tilePosX()][positionCmp.tilePosY()];
            if (tile instanceof WorldMapTile.EntityContainerControl containerControl) {
                containerControl.set(entity);
            }
        }
    }
}
