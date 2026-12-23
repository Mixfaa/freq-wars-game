package com.mixfa.freq_wars.internal.logic.rendering;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class FoundryTest {
    @Test
    void atlasContainsEverySpriteAndFitsItsPages() throws Exception {
        var assets = new FileHandle("../assets");
        var data = new TextureAtlas.TextureAtlasData(assets.child("foundry.atlas"), assets, false);
        var names = new HashSet<String>();
        for (var page : data.getPages()) {
            var image = ImageIO.read(page.textureFile.file());
            for (var region : data.getRegions()) {
                if (region.page != page) continue;
                assertTrue(names.add(region.name));
                assertTrue(region.left + region.width <= image.getWidth());
                assertTrue(region.top + region.height <= image.getHeight());
            }
        }
        for (var definition : com.mixfa.freq_wars.internal.logic.core.StructureDefinition.values())
            assertTrue(names.contains(definition.sprite), definition.label);
        for (var texture : AtlasManagerSystem.Texture.values())
            assertTrue(names.contains(texture.getTextureName()), texture.name());
        for (int i = 0; i < 16; i++) {
            assertTrue(names.contains("floor" + i));
            assertTrue(names.contains("cliff" + i));
        }
        assertTrue(names.containsAll(java.util.List.of("outpost", "pixel", "spawn", "drill1", "drill2", "drill3")));
    }

    @Test
    void cliffsJoinAcrossSharedEdges() {
        var rock = WorldMapTile.obstacle();
        var world = new WorldMapTile[][] {{rock, rock}, {rock, WorldMapTile.empty()}};
        assertEquals(12, MapRenderer.exposedEdges(world, 0, 0));
        assertEquals(11, MapRenderer.exposedEdges(world, 0, 1));
        assertEquals(7, MapRenderer.exposedEdges(world, 1, 0));
    }
}
