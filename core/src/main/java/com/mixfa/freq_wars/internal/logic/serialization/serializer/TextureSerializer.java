package com.mixfa.freq_wars.internal.logic.serialization.serializer;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.internal.logic.rendering.component.TextureComponent;

public class TextureSerializer extends Serializer<TextureComponent> {
    @Override
    public void write(Kryo kryo, Output output, TextureComponent object) {
        output.writeInt(object.ordinal());
    }

    @Override
    public TextureComponent read(Kryo kryo, Input input, Class<? extends TextureComponent> type) {
        return new TextureComponent(input.readInt());
    }
}
