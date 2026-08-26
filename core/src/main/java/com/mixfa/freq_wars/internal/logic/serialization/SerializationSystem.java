package com.mixfa.freq_wars.internal.logic.serialization;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryo.util.DefaultInstantiatorStrategy;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.SeqIdGenerator;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.component.TextureComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.serialization.serializer.*;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.WorldGenerator;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.task.component.TaskComponent;
import com.mixfa.freq_wars.internal.utils.Utils;
import org.objenesis.strategy.StdInstantiatorStrategy;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Arrays;

public class SerializationSystem extends EntitySystem {
    private final Kryo kryo = new Kryo();


    private final MapSystem mapSystem;

    public SerializationSystem(CodeExecutionSystem codeExecutionSystem, MapSystem mapSystem) {
        this.mapSystem = mapSystem;
        var classLoader = codeExecutionSystem.classLoader();
        kryo.setClassLoader(classLoader);
        kryo.setInstantiatorStrategy(new DefaultInstantiatorStrategy(new StdInstantiatorStrategy()));
        kryo.setReferences(true);

        // НЕ СТАВИМ setAutoReset(false)! Оставляем по умолчанию true (или скидываем граф сами)
        kryo.setAutoReset(true);

        // 3. Отключаем строгую регистрацию (чтобы не падал на неизвестных классах)
        kryo.setRegistrationRequired(false);
        kryo.setWarnUnregisteredClasses(true);

        // 4. Регистрируем кастомные сериализаторы
        Utils.registerKryoSerializers(kryo);

        var structControlSerializer = new StructureControlSerializer();
        kryo.addDefaultSerializer(Entity.class, new EntitySerializer());
        kryo.addDefaultSerializer(TextureComponent.class, new TextureSerializer());
        kryo.addDefaultSerializer(StructureComponent.class, new StructureComponentSerializer());
        kryo.addDefaultSerializer(StructureControlImpl.class, structControlSerializer);
        kryo.addDefaultSerializer(ResourceConsumerComponent.class, new ResourceConsumerCompSerializer());

        // 5. Регистрируем явные компоненты

    }

    @Override
    public void addedToEngine(Engine engine) {
        SerializationSupport.instance.init(engine);
    }

    public void save(String filepath) {
        var entities = Arrays.stream(getEngine().getEntities().toArray(Entity.class))
                .filter(Flags::isSerializable)
                .toList();

        try {
            try (var output = new Output(new FileOutputStream(filepath))) {
                output.writeInt(mapSystem.getWorldMapComponent().seed);
                output.writeInt(SeqIdGenerator.entityIdGenerator().idSequence);
                output.writeInt(entities.size());
                for (Entity entity : entities)
                    output.writeInt(Flags.clearFlag(entity.flags, Flags.DESERIALIZATION));
                for (Entity entity : entities)
                    kryo.writeClassAndObject(output, entity);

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

    public void recover(String  filepath) {
        restore();
        restore2(filepath);
    }

    public void restore() {
        for (Entity entity : getEngine().getEntities()) {
            if (!Flags.isSerializable(entity)) continue;
            getEngine().removeEntity(entity);
        }
    }

    public void restore2(String filepath) {
        try {
            try (var input = new Input(new FileInputStream(filepath))) {
                var seed = input.readInt();
                WorldGenerator.generateWorld(mapSystem, seed);
                var idSeq = input.readInt();
                SeqIdGenerator.entityIdGenerator().recover(idSeq);
                var size = input.readInt();
                for (int i = 0; i < size; i++) {
                    var flags = input.readInt();
                    var entity = new Entity();
                    entity.flags = Flags.setFlag(flags, Flags.DESERIALIZATION);
                    SerializationSupport.instance.addEntity(entity);
                }

                for (int i = 0; i < size; i++) {
                    kryo.readClassAndObject(input);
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
                        System.out.println("Entity placed");
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}