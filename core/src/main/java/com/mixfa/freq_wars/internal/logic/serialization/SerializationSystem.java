package com.mixfa.freq_wars.internal.logic.serialization;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.rendering.component.TextureComponent;
import com.mixfa.freq_wars.internal.logic.serialization.serializer.EntitySerializer;
import com.mixfa.freq_wars.internal.logic.serialization.serializer.StructureComponentSerializer;
import com.mixfa.freq_wars.internal.logic.serialization.serializer.StructureControlSerializer;
import com.mixfa.freq_wars.internal.logic.serialization.serializer.TextureSerializer;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

public class SerializationSystem extends EntitySystem {
    private final Kryo kryo = new Kryo() {{
        setRegistrationRequired(false);
        setReferences(true);
        addDefaultSerializer(Entity.class, new EntitySerializer());
        addDefaultSerializer(TextureComponent.class, new TextureSerializer());
//        addDefaultSerializer(StructureComponent.class, new StructureComponentSerializer());
        addDefaultSerializer(StructureControlImpl.class, new StructureControlSerializer());
    }};

    private final ByteArrayOutputStream entitiesStream = new ByteArrayOutputStream();
    private final ByteArrayOutputStream componentsStream = new ByteArrayOutputStream();

    public SerializationSystem(CodeExecutionSystem codeExecutionSystem) {
        var classLoader = (ClassLoader) codeExecutionSystem.getObjectFromCode("ClassLoader", "new Object(){}.getClass().getClassLoader()");
        kryo.setClassLoader(classLoader);
    }

    @Override
    public void addedToEngine(Engine engine) {
        SerializationSupport.instance.init(engine);
    }

    public void save() {
        var entities = Arrays.stream(getEngine().getEntities().toArray(Entity.class))
                .filter(Flags::isSerializable)
                .toList();

        try {
            try (var output = new Output(entitiesStream)) {
                output.writeInt(entities.size());
                for (Entity entity : entities)
                    output.writeInt(entity.flags);
            }

            try (var output2 = new Output(componentsStream)) {
                for (Entity entity : entities)
                    kryo.writeClassAndObject(output2, entity);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void restore() {
        for (Entity entity : getEngine().getEntities()) {
            if (!Flags.isSerializable(entity)) continue;
            getEngine().removeEntity(entity);
        }

        try {

            try (var input = new Input(entitiesStream.toByteArray())) {
                var size = input.readInt();
                for (int i = 0; i < size; i++) {
                    var flags = input.readInt();
                    var entity = new Entity();
                    entity.flags = flags;

                    getEngine().addEntity(entity);
                }
            }

            try (var input = new Input(componentsStream.toByteArray())) {
                var ent = kryo.readClassAndObject(input);
                while (ent != null) {
                    ent = kryo.readClassAndObject(input);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
