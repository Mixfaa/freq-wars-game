package com.mixfa.freq_wars.internal.logic.rendering;


import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.EnumMap;
import java.util.Map;

public class AtlasManagerSystem extends EntitySystem {
    @Getter
    @RequiredArgsConstructor
    public enum Texture {
        DRONE_1("drone-1"),
        DRONE_2("drone-2"),
        DRONE_3("drone-3"),
        FOOD_BOT("food-bot"),
        ROBOT("robot"),
        PLAYER("ninja"),
        SWORD("sword");

        private final String textureName;
    }

    @Getter
    private TextureAtlas atlas;

    @Override
    public void addedToEngine(Engine engine) {
        atlas = new TextureAtlas("foundry.atlas");
        super.addedToEngine(engine);
    }

    private final Map<Texture, TextureRegion> textureCache = new EnumMap<>(Texture.class);

    public TextureRegion region(Texture texture) {
        return textureCache.computeIfAbsent(texture, key -> findRegion(key.getTextureName()));
    }

    public TextureRegion findRegion(String name) {
        return atlas.findRegion(name);
    }
}
