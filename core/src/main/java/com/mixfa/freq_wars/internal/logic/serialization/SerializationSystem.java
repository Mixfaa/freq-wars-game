package com.mixfa.freq_wars.internal.logic.serialization;

import com.badlogic.ashley.core.*;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryo.util.DefaultInstantiatorStrategy;
import com.esotericsoftware.kryo.util.MapReferenceResolver;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.component.TextureComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.resource.ResourceTokenImpl;
import com.mixfa.freq_wars.internal.logic.serialization.serializer.*;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.ui.NotificationDisplay;
import com.mixfa.freq_wars.internal.utils.Utils;
import org.objenesis.strategy.StdInstantiatorStrategy;

import java.io.FileInputStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class SerializationSystem extends EntitySystem {
    private final NotificationDisplay notifications;
    private final Kryo kryo;
    private final SerializationSupport pending = new SerializationSupport();
    private final EntityFactory factory;
    private final MapSystem mapSystem;
    private final CloudStorageSystem cloudStorageSystem;

    public SerializationSystem(EntityFactory factory, TokenTable tokens, NotificationDisplay notifications,
                               CodeExecutionSystem codeExecutionSystem, MapSystem mapSystem, CloudStorageSystem cloudStorageSystem) {
        this(factory, tokens, notifications, new Kryo(codeExecutionSystem.resolver(), new MapReferenceResolver()), mapSystem, cloudStorageSystem);
        kryo.setClassLoader(codeExecutionSystem.classLoader());
    }

    SerializationSystem(EntityFactory factory, TokenTable tokens, NotificationDisplay notifications,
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

        kryo.addDefaultSerializer(ResourceTokenImpl.class, new TokenSerializer(tokens));
        var structControlSerializer = new StructureControlSerializer(pending);
        kryo.addDefaultSerializer(Entity.class, new EntitySerializer(pending));
        kryo.addDefaultSerializer(TextureComponent.class, new TextureSerializer(pending));
        kryo.addDefaultSerializer(StructureComponent.class, new StructureComponentSerializer());
        kryo.addDefaultSerializer(StructureControlImpl.class, structControlSerializer);
        kryo.addDefaultSerializer(ResourceConsumerComponent.class, new ResourceConsumerCompSerializer(pending));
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
                    output.writeInt(factory.sequence());

                    var cloudStorageResources = new HashMap<>(cloudStorageSystem.resourcesUnsafe());
                    kryo.writeClassAndObject(output, cloudStorageResources);

                    output.writeInt(entities.size());
                    for (Entity entity : entities)
                        output.writeInt(Flags.clearFlag(entity.flags, Flags.DESERIALIZATION));

                    for (Entity entity : entities) {
                        output.writeInt(Flags.extractId(entity.flags)); // ID сущности
                        var components = entity.getComponents();
                        output.writeInt(components.size());
                        for (var component : components) {
                            kryo.writeObject(output, component.getClass().getName());
                            kryo.writeClassAndObject(output, component);
                        }
                    }
                }
            });
            return true;
        } catch (Exception e) {
            notifications.add("Game not saved", e.toString(), NotificationType.BAD);
            e.printStackTrace();
            return false;
        } finally {
            kryo.reset();
        }
    }

    public boolean recover(String filepath) {
        try (var input = new Input(new FileInputStream(filepath))) {
            int seed = input.readInt();
            int idSequence = input.readInt();
            if (idSequence < 1 || idSequence >= Flags.MAX_ID)
                throw new IllegalArgumentException("Invalid ID sequence");

            if (!(kryo.readClassAndObject(input) instanceof Map<?, ?> saved))
                throw new IllegalArgumentException("Missing storage");
            var resources = new HashMap<ResourceType, Long>();
            saved.forEach((key, value) -> {
                if (!(key instanceof ResourceType resource) || !(value instanceof Long quantity))
                    throw new IllegalArgumentException("Invalid resource entry");
                resources.put(resource, quantity);
            });
            readEntities(input, idSequence);

            // Keep the current world intact until all entity references have resolved.
            getEngine().removeAllEntities();
            factory.recover(idSequence);
            for (var system : getEngine().getSystems())
                if (system instanceof InitializableSystem initializable)
                    initializable.initialize(seed);

            var storage = cloudStorageSystem.resourcesUnsafe();
            storage.clear();
            storage.putAll(resources);
            pending.addEntitiesToEngine();
            restoreTileOccupants();
            return true;
        } catch (Exception e) {
            notifications.add("Save not loaded", e.toString(), NotificationType.BAD);
            e.printStackTrace();
            return false;
        } finally {
            pending.clearPendingEntities();
            kryo.reset();
        }
    }

    private void readEntities(Input input, int idSequence) {
        int count = input.readInt();
        if (count < 0 || count > idSequence)
            throw new IllegalArgumentException("Invalid entity count");

        for (int i = 0; i < count; i++) {
            var entity = new Entity();
            entity.flags = Flags.setFlag(input.readInt(), Flags.DESERIALIZATION);
            if (!Flags.isSerializable(entity) || Flags.extractId(entity.flags) > idSequence)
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
                entity.add(component);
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
