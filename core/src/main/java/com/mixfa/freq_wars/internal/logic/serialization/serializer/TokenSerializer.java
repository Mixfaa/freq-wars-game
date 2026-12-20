package com.mixfa.freq_wars.internal.logic.serialization.serializer;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.resource.ResourceTokenImpl;
import lombok.RequiredArgsConstructor;

/** Keep the original single-long record representation, excluding the session owner. */
@RequiredArgsConstructor
public final class TokenSerializer extends Serializer<ResourceTokenImpl> {
    private final TokenTable tokens;

    @Override
    public void write(Kryo kryo, Output output, ResourceTokenImpl token) {
        kryo.writeObject(output, token.id());
    }

    @Override
    public ResourceTokenImpl read(Kryo kryo, Input input, Class<? extends ResourceTokenImpl> type) {
        return tokens.resolve(kryo.readObject(input, Long.class));
    }
}
