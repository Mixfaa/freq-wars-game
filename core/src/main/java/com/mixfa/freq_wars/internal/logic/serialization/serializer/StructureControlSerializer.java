package com.mixfa.freq_wars.internal.logic.serialization.serializer;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.api.model.control.PacketReceivedHandler;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.PortsImpl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSupport;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;

import java.util.Date;
import java.util.List;
import java.util.Map;

public class StructureControlSerializer extends Serializer<StructureControlImpl> {
    @Override
    public void write(Kryo kryo, Output output, StructureControlImpl object) {
        output.writeInt(Flags.extractId(object.entity.flags));
        output.writeInt(object.flags());
        output.writeInt(object.x());
        output.writeInt(object.y());
        kryo.writeClassAndObject(output, object.onTokenReceived);
        kryo.writeClassAndObject(output, object.ports());
        kryo.writeClassAndObject(output, object.data());
    }

    @Override
    public StructureControlImpl read(Kryo kryo, Input input, Class<? extends StructureControlImpl> type) {
        var serializationSupport = SerializationSupport.instance;

        var ent = serializationSupport.findById(input.readInt());
        var networkModel = serializationSupport.getSystem(NetworkModel.class);
        var structSystem = serializationSupport.getSystem(StructureSystem.class);


        var flags = input.readInt();
        var x = input.readInt();
        var y = input.readInt();
        var handlers = (Map<? extends PacketReceivedHandler, Boolean>) kryo.readClassAndObject(input);
        var ports = (PortsImpl) kryo.readClassAndObject(input);
        var data = (List<NetworkStructData>) kryo.readClassAndObject(input);





        return null;
    }
}
