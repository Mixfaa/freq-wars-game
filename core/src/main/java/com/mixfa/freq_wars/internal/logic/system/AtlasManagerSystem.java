package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.internal.logic.component.TextureComponent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.EnumMap;
import java.util.Map;

public class AtlasManagerSystem extends EntitySystem {
    @Getter
    @RequiredArgsConstructor
    public enum Texture {
        MINER("drill"),
        PROCESSOR("processor");

        private final String textureName;
    }

    @Getter
    private static TextureAtlas atlas;

    @Override
    public void addedToEngine(Engine engine) {
        atlas = new TextureAtlas("texture.atlas");
    }

    private final Map<Texture, TextureComponent> textureCache = new EnumMap<>(Texture.class);

    public TextureComponent createComponentFor(Texture texture) {
        return textureCache.putIfAbsent(texture, new TextureComponent(findRegion(texture.getTextureName())));
    }

    public TextureRegion findRegion(String name) {
        return atlas.findRegion(name);
    }
}
