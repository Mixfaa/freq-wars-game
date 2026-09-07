package com.mixfa.freq_wars.internal.logic.serialization;

import com.badlogic.ashley.core.*;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryo.util.DefaultInstantiatorStrategy;
import com.esotericsoftware.kryo.util.MapReferenceResolver;
import com.mixfa.freq_wars.api.model.NotificationType;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.GameEngineWrapper;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.SeqIdGenerator;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.component.TextureComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.serialization.serializer.*;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.ui.ErrorDisplay;
import com.mixfa.freq_wars.internal.logic.ui.NotificationDisplay;
import com.mixfa.freq_wars.internal.utils.Utils;
import org.objenesis.strategy.StdInstantiatorStrategy;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class SerializationSystem extends EntitySystem {
    private final Kryo kryo;
    private final MapSystem mapSystem;
    private final CloudStorageSystem cloudStorageSystem;

    public SerializationSystem(CodeExecutionSystem codeExecutionSystem, MapSystem mapSystem, CloudStorageSystem cloudStorageSystem) {
        this.mapSystem = mapSystem;
        this.cloudStorageSystem = cloudStorageSystem;
        var classLoader = codeExecutionSystem.classLoader();
        var classResolver = codeExecutionSystem.resolver();
        kryo = new Kryo(classResolver, new MapReferenceResolver());
        kryo.setClassLoader(classLoader);
        kryo.setInstantiatorStrategy(new DefaultInstantiatorStrategy(new StdInstantiatorStrategy()));
        kryo.setReferences(true);
        kryo.setAutoReset(true);
        kryo.setRegistrationRequired(false);
        kryo.setWarnUnregisteredClasses(true);

        Utils.registerKryoSerializers(kryo);

        var structControlSerializer = new StructureControlSerializer();
        kryo.addDefaultSerializer(Entity.class, new EntitySerializer());
        kryo.addDefaultSerializer(TextureComponent.class, new TextureSerializer());
        kryo.addDefaultSerializer(StructureComponent.class, new StructureComponentSerializer());
        kryo.addDefaultSerializer(StructureControlImpl.class, structControlSerializer);
        kryo.addDefaultSerializer(ResourceConsumerComponent.class, new ResourceConsumerCompSerializer());
    }

    @Override
    public void addedToEngine(Engine engine) {
        SerializationSupport.instance.init(engine);
        super.addedToEngine(engine);
    }

    public void saveGameTo(String filepath) {
        var entities = Arrays.stream(getEngine().getEntities().toArray(Entity.class))
                .filter(Flags::isSerializable)
                .toList();

        try {
            try (var output = new Output(new FileOutputStream(filepath))) {
                output.writeInt(MapSystem.getWorldMapComponent().seed);
                output.writeInt(SeqIdGenerator.entityIdGenerator().idSequence);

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
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * seed
     * idseq
     * entities size
     */

    public void recover(String filepath) {
        clearEngine();
        loadSave(filepath);
    }

    public void clearEngine() {
        getEngine().removeAllEntities();
    }

    public void loadSave(String filepath) {
        try {
            try (var input = new Input(new FileInputStream(filepath))) {
                var seed = input.readInt();
                var idSeq = input.readInt();
                SeqIdGenerator.entityIdGenerator().recover(idSeq);

                for (EntitySystem system : getEngine().getSystems())
                    if (system instanceof InitializableSystem initializableSystem)
                        initializableSystem.initialize(seed);

                var cloudStorageResourcesDeserialized = (Map<ResourceType,Long>) kryo.readClassAndObject(input);
                var cloudStorageResources = cloudStorageSystem.resourcesUnsafe();
                cloudStorageResources.putAll(cloudStorageResourcesDeserialized);

                var size = input.readInt();
                for (int i = 0; i < size; i++) {
                    var flags = input.readInt();
                    var entity = new Entity();
                    entity.flags = Flags.setFlag(flags, Flags.DESERIALIZATION);
                    SerializationSupport.instance.addEntity(entity);
                }
                for (int i = 0; i < size; i++) {
                    int entityId = input.readInt();
                    var entity = SerializationSupport.instance.findById(entityId);
                    assert entity != null;
                    int compSize = input.readInt();
                    for (int c = 0; c < compSize; c++) {
                        var compClassName = kryo.readObject(input, String.class);
                        var comp = (Component) kryo.readClassAndObject(input);
                        entity.add(comp);
                    }
                }

                SerializationSupport.instance.addEntitiesToEngine();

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

        } catch (Exception ex) {
            NotificationDisplay.instance.add("Save not loaded", "Error during loading save: " + ex.getLocalizedMessage(), NotificationType.BAD);
            ex.printStackTrace();
        }
    }
}