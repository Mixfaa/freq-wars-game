package com.mixfa.freq_wars.internal.logic.serialization.serializer;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.time.TickClock;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSupport;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
public class ResourceConsumerCompSerializer extends Serializer<ResourceConsumerComponent> {
    private final SerializationSupport serializationSupport;

    @Override
    public void write(Kryo kryo, Output output, ResourceConsumerComponent object) {
        output.writeInt(Flags.extractId(object.entity.flags));
        kryo.writeClassAndObject(output, object.resources);
        kryo.writeClassAndObject(output, object.clock);
    }

    @Override
    public ResourceConsumerComponent read(Kryo kryo, Input input, Class<? extends ResourceConsumerComponent> type) {

        var ent = serializationSupport.findById(input.readInt());
        var resources = kryo.readClassAndObject(input);
        var clock = kryo.readClassAndObject(input);

        return new ResourceConsumerComponent(
                ent,
                (Map<ResourceType, Long>) resources,
                (TickClock) clock,
                serializationSupport.getSystem(StructureSystem.class)
        );
    }
}
