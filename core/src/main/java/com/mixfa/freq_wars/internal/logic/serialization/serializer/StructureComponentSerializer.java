package com.mixfa.freq_wars.internal.logic.serialization.serializer;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

public class StructureComponentSerializer extends Serializer<StructureComponent> {
    @Override
    public void write(Kryo kryo, Output output, StructureComponent object) {
        output.writeInt(object.type.ordinal());
        output.writeInt(object.level.ordinal());
        kryo.writeObject(output, object.resources);
        kryo.writeObject(output, object.structControl);
    }

    @Override
    public StructureComponent read(Kryo kryo, Input input, Class<? extends StructureComponent> type) {
        return null;
    }
}
