package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import lombok.Getter;

public class AtlasManagerSystem extends EntitySystem {
    @Getter
    private static TextureAtlas atlas;

    @Override
    public void addedToEngine(Engine engine) {
        atlas = new TextureAtlas("texture.atlas");
    }

    public TextureRegion findRegion(String name) {
        return atlas.findRegion(name);
    }
}
