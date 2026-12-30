package com.mixfa.freq_wars.internal.logic.serialization.serializer;

import com.badlogic.ashley.core.Entity;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.api.control.PortDirection;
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
    private boolean directedPortsFormat;

    public void sharedSettingsFormat(boolean sharedSettingsFormat) {
        this.sharedSettingsFormat = sharedSettingsFormat;
    }

    public void directedPortsFormat(boolean directedPortsFormat) {
        this.directedPortsFormat = directedPortsFormat;
    }

    @Override
    public void write(Kryo kryo, Output output, StructureControlImpl object) {
        output.writeInt(Flags.extractId(object.entity.flags));
        output.writeInt(object.flags());
        output.writeInt(object.x());
        output.writeInt(object.y());

        kryo.writeClassAndObject(output, object.structureSettings());

        var ports = object.ports();
        var allPorts = ports.getAllEntities();

        output.writeInt(allPorts.size());
        for (Entity port : allPorts) {
            output.writeInt(Flags.hasFlag(port.flags, Flags.CLOUD_STORAGE) ? 0 : Flags.extractId(port.flags));
            output.writeByte(ports.directionOfEntity(port).ordinal());
        }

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

        var ports = new PortsImpl();
        StructureControlImpl control = structureCmp != null
                ? structureCmp.structControl
                : new StructureControlImpl(ent, ports, new StructureSettings(), networkModel, structSystem);
        if (structureCmp == null) control.flags(flags);
        // Register before reading settings/handlers so cyclic references back to this control resolve.
        kryo.reference(control);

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
        for (int i = 0; i < size; i++) {
            var id = input.readInt();
            var direction = directedPortsFormat ? PortDirection.values()[input.readByte()] : PortDirection.BOTH;
            ports.connectEntity(serializationSupport.resolvePort(id), direction);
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

        if (structureCmp != null) return control;

        control.structureSettings(settings);
        return control;
    }
}
