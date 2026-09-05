package com.mixfa.freq_wars.internal.logic.serialization.serializer;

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
        if (entity == null) {
            output.writeInt(-1);
            return;
        }
        output.writeInt(Flags.extractId(entity.flags));
    }

    @Override
    public Entity read(Kryo kryo, Input input, Class<? extends Entity> type) {
        int id = input.readInt();
        if (id == -1) return null;
        var entity = SerializationSupport.instance.findById(id);
        if (entity == null) {
            throw new IllegalStateException("Entity with id " + id + " not found in SerializationSupport during deserialization");
        }
        return entity;
    }
}