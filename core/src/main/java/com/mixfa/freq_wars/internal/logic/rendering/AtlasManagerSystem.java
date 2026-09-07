package com.mixfa.freq_wars.internal.logic.rendering;


import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.mixfa.freq_wars.internal.logic.rendering.component.TextureComponent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.EnumMap;
import java.util.Map;

public class AtlasManagerSystem extends EntitySystem {
    @Getter
    @RequiredArgsConstructor
    public enum Texture {
        MINER("drill"),
        PROCESSOR("processor"),
        DRONE_1("drone-1"),
        DRONE_2("drone-2"),
        DRONE_3("drone-3"),
        FOOD_BOT("food-bot"),
        ROBOT("robot"),
        STRUCTURE("router"),
        DATABASE("database"),
        TRANSMITTER("transmitter"),
        HEALER("healer"),
        EVIL_CORE("evil"),
        JAMMER("jammer"),
        RADAR("radar"),
        TASK_STORAGE("task-storage"),
        PORTABLE_JAMMER("portable-jammer"),;

        private final String textureName;
    }

    @Getter
    private static TextureAtlas atlas;

    @Override
    public void addedToEngine(Engine engine) {
        atlas = new TextureAtlas("texture.atlas");
        super.addedToEngine(engine);
    }

    private final Map<Texture, TextureComponent> textureCache = new EnumMap<>(Texture.class);

    public TextureComponent getComponentFor(Texture texture) {
        return textureCache.computeIfAbsent(
                texture,
                (text) -> new TextureComponent(findRegion(text.getTextureName()), texture)
        );
    }

    public TextureRegion findRegion(String name) {
        return atlas.findRegion(name);
    }
}