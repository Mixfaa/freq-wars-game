package com.mixfa.freq_wars.internal.logic.serialization.serializer;

import com.badlogic.ashley.core.Entity;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.api.model.control.PacketHandlerWrapper;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.impl.PortsImpl;
import com.mixfa.freq_wars.internal.logic.core.shared.PortObjectMapImpl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSupport;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;

import java.util.Set;

public class StructureControlSerializer extends Serializer<StructureControlImpl> {
    @Override
    public void write(Kryo kryo, Output output, StructureControlImpl object) {
        output.writeInt(Flags.extractId(object.entity.flags));
        output.writeInt(object.flags());
        output.writeInt(object.x());
        output.writeInt(object.y());

        kryo.writeClassAndObject(output, object.data());

        var ports = object.ports().getPorts();

        output.writeInt(ports.size());
        for (Entity port : ports)
            output.writeInt(Flags.extractId(port.flags));

        var handlers = object.packetHandlers();
        output.writeInt(handlers.length);
        for (PacketHandlerWrapper handler : handlers)
            kryo.writeClassAndObject(output, handler);
    }

    @Override
    public StructureControlImpl read(Kryo kryo, Input input, Class<? extends StructureControlImpl> type) {
        var serializationSupport = SerializationSupport.instance;

        var entityId = input.readInt();
        var ent = serializationSupport.findById(entityId);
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

        for (NetworkStructData datum : data)
            if (datum instanceof NetworkStructData.BalancingData balancingData)
                balancingData.getTable().values().forEach(table -> networkModel.onPortObjectMapDeserialized(entityId, (PortObjectMapImpl<?>) table));

        var size = input.readInt();
        var entities = new Entity[size];
        for (int i = 0; i < size; i++) {
            var id = input.readInt();
            entities[i] = serializationSupport.findById(id);
        }

        var handlersSize = input.readInt();
        var handlers = new PacketHandlerWrapper[handlersSize];
        System.out.println(kryo.getClassLoader());
        System.out.println(kryo.getClassLoader().getClass());
        for (int i = 0; i < handlers.length; i++) {
            handlers[i] = (PacketHandlerWrapper) kryo.readClassAndObject(input);
        }

        var ports = new PortsImpl(entities);

        return new StructureControlImpl(ent,
                ports,
                handlers,
                data,
                flags, x, y, networkModel, structSystem);
    }
}