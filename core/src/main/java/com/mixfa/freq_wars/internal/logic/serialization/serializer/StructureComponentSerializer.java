package com.mixfa.freq_wars.internal.logic.serialization.serializer;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.network.NetworkStructureLevel;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

import java.util.Map;

public class StructureComponentSerializer extends Serializer<StructureComponent> {
    private static final StructureType[] types = StructureType.values();
    private static final NetworkStructureLevel[] levels = NetworkStructureLevel.values();

    @Override
    public void write(Kryo kryo, Output output, StructureComponent object) {
        output.writeInt(object.type.ordinal());
        output.writeInt(object.level.ordinal());
        kryo.writeClassAndObject(output, object.resources);
        kryo.writeClassAndObject(output, object.structControl);
        kryo.writeClassAndObject(output, object.impl);
    }

    @Override
    public StructureComponent read(Kryo kryo, Input input, Class<? extends StructureComponent> type) {
        var sttype = types[input.readInt()];
        var level = levels[input.readInt()];
        var resources = kryo.readClassAndObject(input);
        var structControl = kryo.readClassAndObject(input);
        var impl = kryo.readClassAndObject(input);

        return new StructureComponent(
                sttype,
                (StructureControlImpl) structControl,
                (Map<ResourceType, Long>) resources,
                level,
                (Structure) impl
        );
    }
}
