package com.mixfa.freq_wars.internal.logic.serialization.serializer;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.rendering.component.TextureComponent;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSupport;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TextureSerializer extends Serializer<TextureComponent> {
    private final SerializationSupport serializationSupport;

    private static final AtlasManagerSystem.Texture[] textures = AtlasManagerSystem.Texture.values();
    @Override
    public void write(Kryo kryo, Output output, TextureComponent object) {
        output.writeInt(object.texture.ordinal());
    }

    @Override
    public TextureComponent read(Kryo kryo, Input input, Class<? extends TextureComponent> type) {
        var texture = textures[input.readInt()];
        return serializationSupport.atlasManagerSystem().getComponentFor(texture);
    }
}