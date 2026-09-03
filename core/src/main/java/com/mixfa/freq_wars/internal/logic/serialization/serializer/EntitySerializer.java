package com.mixfa.freq_wars.internal.logic.serialization.serializer;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSupport;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EntitySerializer extends Serializer<Entity> {
    @Override
    public void write(Kryo kryo, Output output, Entity entity) {
        output.writeInt(entity.flags);
        output.writeInt(entity.getComponents().size());
        for (Component component : entity.getComponents()) {
//            log.warn("Serializing component: {} {}", component, component.getClass());
            kryo.writeObject(output, component.getClass().getName());
            kryo.writeClassAndObject(output, component);
        }
    }

    @Override
    public Entity read(Kryo kryo, Input input, Class<? extends Entity> type) {
        var entity = SerializationSupport.instance.findById(Flags.extractId(input.readInt()));
        assert entity != null;

        var size = input.readInt();
        for (int i = 0; i < size; i++) {
            var name = kryo.readObject(input, String.class);
//            log.warn("Reading component: {}", name);
            var comp = kryo.readClassAndObject(input);
            entity.add((Component) comp);
            System.out.println("Component added: " + comp + " " + comp.getClass());
        }

        return entity;
    }
}