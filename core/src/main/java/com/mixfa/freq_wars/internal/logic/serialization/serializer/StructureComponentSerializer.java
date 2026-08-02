package com.mixfa.freq_wars.internal.logic.serialization.serializer;

import com.badlogic.ashley.core.Entity;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.StructureType;
import com.mixfa.freq_wars.api.model.control.NetworkStructureLevel;
import com.mixfa.freq_wars.api.model.control.PacketReceivedHandler;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.PortsImpl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSupport;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class StructureComponentSerializer extends Serializer<StructureComponent> {
    @Override
    public void write(Kryo kryo, Output output, StructureComponent object) {
        output.writeInt(object.type.ordinal());
        output.writeInt(object.level.ordinal());
        kryo.writeClassAndObject(output, object.resources);
        kryo.writeClassAndObject(output, object.structControl);
        kryo.writeClassAndObject(output, object.data);
        kryo.writeClassAndObject(output, object.onTokenReceived);

        var ports = object.ports.getPorts();

        // 10 entities
        for (Entity port : ports)
            if (port == null)
                output.writeInt(-1);
            else
                output.writeInt(Flags.extractId(port.flags));
    }

    @Override
    public StructureComponent read(Kryo kryo, Input input, Class<? extends StructureComponent> type) {
        var sttype = StructureType.values()[input.readInt()];
        var level = NetworkStructureLevel.values()[input.readInt()];
        var resources = kryo.readClassAndObject(input);
        var structControl = kryo.readClassAndObject(input);
        var data = kryo.readClassAndObject(input);
        var onTokenReceived = kryo.readClassAndObject(input);

        var serializationSupport = SerializationSupport.instance;

        var entities = new Entity[10];
        for (int i = 0; i < 10; i++) {
            var id = input.readInt();
            entities[i] = serializationSupport.findById(id);
        }

        var ports = new PortsImpl(entities);

        return new StructureComponent(
                sttype,
                (StructureControlImpl) structControl,
                ports,
                (List<NetworkStructData>) data,
                (Map<ResourceType, Long>) resources,
                (Map<PacketReceivedHandler, Boolean>) onTokenReceived,
                level,
                serializationSupport.getSystem(StructureSystem.class)
        );

    }
}
