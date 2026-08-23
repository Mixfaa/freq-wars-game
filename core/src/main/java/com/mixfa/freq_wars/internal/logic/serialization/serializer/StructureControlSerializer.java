package com.mixfa.freq_wars.internal.logic.serialization.serializer;

import com.badlogic.ashley.core.Entity;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.api.model.control.PacketReceivedHandler;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.impl.PortsImpl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSupport;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;

import java.util.Map;
import java.util.Set;

public class StructureControlSerializer extends Serializer<StructureControlImpl> {
    @Override
    public void write(Kryo kryo, Output output, StructureControlImpl object) {
        output.writeInt(Flags.extractId(object.entity.flags));
        output.writeInt(object.flags());
        output.writeInt(object.x());
        output.writeInt(object.y());

        kryo.writeClassAndObject(output, object.data());
        kryo.writeClassAndObject(output, object.onTokenReceived());

        var ports = object.ports().getPorts();

        // 10 entities
        for (Entity port : ports)
            if (port == null)
                output.writeInt(-1);
            else
                output.writeInt(Flags.extractId(port.flags));
    }

    @Override
    public StructureControlImpl read(Kryo kryo, Input input, Class<? extends StructureControlImpl> type) {
        var serializationSupport = SerializationSupport.instance;

        var ent = serializationSupport.findById(input.readInt());
        assert ent != null;

        var structureCmp = StructureComponent.mapper.get(ent);
        if (structureCmp != null)
            return structureCmp.structControl;

        var networkModel = serializationSupport.getSystem(NetworkModel.class);
        var structSystem = serializationSupport.getSystem(StructureSystem.class);

        var flags = input.readInt();
        var x = input.readInt();
        var y = input.readInt();

        var data = (Set<NetworkStructData>) kryo.readClassAndObject(input);
        var onTokenReceived = kryo.readClassAndObject(input);

        var entities = new Entity[10];
        for (int i = 0; i < 10; i++) {
            var id = input.readInt();
            entities[i] = serializationSupport.findById(id);
        }

        var ports = new PortsImpl(entities);

        return new StructureControlImpl(ent,
                (Map<PacketReceivedHandler, Boolean>) onTokenReceived,
                ports,
                data,
                flags, x, y, networkModel, structSystem);
    }
}