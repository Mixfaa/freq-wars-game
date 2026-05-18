package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.math.Vector3;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.utils.GameConstants;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;

public class UIRenderingSystem extends EntitySystem {
    private final ImGuiImplGlfw imGuiGlfw;
    private final ImGuiImplGl3 imGuiGl3;
    private final Camera camera;
    private final CloudStorageSystem cloudStorageSystem;

    public UIRenderingSystem(ImGuiImplGlfw imGuiGlfw, ImGuiImplGl3 imGuiGl3, Camera camera, CloudStorageSystem cloudStorageSystem) {
        super(1000);
        this.imGuiGlfw = imGuiGlfw;
        this.imGuiGl3 = imGuiGl3;
        this.camera = camera;
        this.cloudStorageSystem = cloudStorageSystem;
    }

    @Override
    public void update(float deltaTime) {
        imGuiGlfw.newFrame();
        imGuiGl3.newFrame();
        ImGui.newFrame();

        var x = Gdx.input.getX();
        var y = Gdx.input.getY();

        var coords = new Vector3(x, y, 0);
        camera.unproject(coords);
        coords.x = (int) (coords.x / GameConstants.TILE_WIDTH);
        coords.y = (int) (coords.y / GameConstants.TILE_HEIGHT);

        ImGui.begin("###poswindow", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

        ImGui.textUnformatted(
                String.format("Position: %.0f : %.0f", coords.x, coords.y)
        );

        var ores = cloudStorageSystem.getStorage();
        ImGui.textUnformatted(
                String.format(
                        "Ores:\nAlpha: %d\nBeta: %d\nGamma: %d\nCloud: %d", ores.getOrDefault(ResourceType.ORE_ALPHA, 0L), ores.getOrDefault(ResourceType.ORE_BETA, 0L), ores.getOrDefault(ResourceType.ORE_GAMMA, 0L), ores.getOrDefault(ResourceType.CLOUD_TOKEN, 0L)
                )
        );
        ImGui.end();

        ImGui.render();
        imGuiGl3.renderDrawData(ImGui.getDrawData());
    }
}
