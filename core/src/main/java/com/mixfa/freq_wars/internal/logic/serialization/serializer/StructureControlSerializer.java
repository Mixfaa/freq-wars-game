package com.mixfa.freq_wars.internal.logic.serialization.serializer;

import com.badlogic.ashley.core.Entity;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.api.network.PacketHandlerWrapper;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.impl.PortsImpl;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.StructureSettings;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSupport;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@RequiredArgsConstructor
public class StructureControlSerializer extends Serializer<StructureControlImpl> {
    private final SerializationSupport serializationSupport;
    private boolean sharedSettingsFormat;

    public void sharedSettingsFormat(boolean sharedSettingsFormat) {
        this.sharedSettingsFormat = sharedSettingsFormat;
    }

    @Override
    public void write(Kryo kryo, Output output, StructureControlImpl object) {
        output.writeInt(Flags.extractId(object.entity.flags));
        output.writeInt(object.flags());
        output.writeInt(object.x());
        output.writeInt(object.y());

        kryo.writeClassAndObject(output, object.structureSettings());

        var ports = object.ports().getPorts();

        output.writeInt(ports.size());
        for (Entity port : ports)
            output.writeInt(Flags.hasFlag(port.flags, Flags.CLOUD_STORAGE) ? 0 : Flags.extractId(port.flags));

    }

    @Override
    public StructureControlImpl read(Kryo kryo, Input input, Class<? extends StructureControlImpl> type) {

        var entityId = input.readInt();
        var ent = serializationSupport.findById(entityId);

        var structureCmp = StructureComponent.mapper.get(ent);

        var networkModel = serializationSupport.getSystem(NetworkModel.class);
        var structSystem = serializationSupport.getSystem(StructureSystem.class);

        var flags = input.readInt();
        // Keep consuming coordinates from the existing save layout; the control now derives them from its entity.
        input.readInt();
        input.readInt();

        StructureSettings settings;
        Set<NetworkStructData> data = null;
        if (sharedSettingsFormat) {
            settings = (StructureSettings) kryo.readClassAndObject(input);
            if (settings == null) throw new IllegalArgumentException("Missing structure settings");
        } else {
            data = (Set<NetworkStructData>) kryo.readClassAndObject(input);
            settings = null;
        }

        var size = input.readInt();
        var entities = new Entity[size];
        for (int i = 0; i < size; i++) {
            var id = input.readInt();
            entities[i] = serializationSupport.resolvePort(id);
        }

        if (!sharedSettingsFormat) {
            var handlersSize = input.readInt();
            var handlers = new PacketHandlerWrapper[handlersSize];
            for (int i = 0; i < handlers.length; i++)
                handlers[i] = (PacketHandlerWrapper<?>) kryo.readClassAndObject(input);

            settings = new StructureSettings();
            if (data != null) settings.data().addAll(data);
            settings.packetHandlers(handlers);
        }

        if (structureCmp != null) return structureCmp.structControl;
        var ports = new PortsImpl(entities);

        var control = new StructureControlImpl(ent,
                ports,
                settings,
                networkModel,
                structSystem);
        control.flags(flags);
        return control;
    }
}
