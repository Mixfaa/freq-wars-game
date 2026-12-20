package com.mixfa.freq_wars.internal.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.carrotsearch.hppc.ObjectLongHashMap;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.serializers.ImmutableCollectionsSerializers;
import com.mixfa.freq_wars.api.*;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.EnemyType;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.resource.ResourceTokenImpl;
import imgui.ImGui;
import imgui.ImVec4;
import imgui.flag.ImGuiCond;

import java.util.Map;
import java.util.Set;
import javax.lang.model.element.ElementKind;

public class Utils {
    private Utils() {
    }

    public static boolean checkHealthAndResourceConsumer(
            HealthComponent hc,
            ResourceConsumerComponent rcc) {
        var working = hc.isWorking();
        var fullOfResource = rcc.tryConsumeResources();

        return working && fullOfResource;
    }

    public static void renderImGuiResourceTableAndPerSecond(String name, Set<Map.Entry<ResourceType, Long>> entrySet, int tickDuration) {
        renderImGuiResourceTableAndPerSecond(name, entrySet, tickDuration, 0);
    }

    public static void renderImGuiResourceTableAndPerSecond(String name, ObjectLongHashMap<ResourceType> map, int tickDuration, int tableFlags) {
        ImGui.text(name);
        ImGui.beginTable(name, 3, tableFlags, 250.f, 0f);
        ImGui.tableSetupColumn("Resource");
        ImGui.tableSetupColumn("Amount");
        ImGui.tableSetupColumn("Per sec");
        ImGui.tableHeadersRow();

        for (ResourceType type : ResourceType.VALUES) {
            var amount = map.get(type);
            if (amount == 0) continue;

            ImGui.tableNextRow();
            ImGui.tableSetColumnIndex(0);
            ImGui.text(type.name());
            ImGui.tableSetColumnIndex(1);
            ImGui.text(String.valueOf(amount));
            ImGui.tableSetColumnIndex(2);
            ImGui.text(String.valueOf(((float) (amount) / ((float) tickDuration / GameConstants.TICKS_PER_SECOND))));
        }


        ImGui.endTable();
    }

    public static void renderImGuiResourceTableAndPerSecond(String name, Set<Map.Entry<ResourceType, Long>> entrySet, int tickDuration, int tableFlags) {
        ImGui.text(name);
        ImGui.beginTable(name, 3, tableFlags, 250.f, 0f);
        ImGui.tableSetupColumn("Resource");
        ImGui.tableSetupColumn("Amount");
        ImGui.tableSetupColumn("Per sec");
        ImGui.tableHeadersRow();

        for (Map.Entry<ResourceType, Long> entry : entrySet) {
            ImGui.tableNextRow();
            ImGui.tableSetColumnIndex(0);
            ImGui.text(entry.getKey().name());
            ImGui.tableSetColumnIndex(1);
            ImGui.text(String.valueOf(entry.getValue()));
            ImGui.tableSetColumnIndex(2);
            ImGui.text(String.valueOf(((float) (entry.getValue()) / ((float) tickDuration / GameConstants.TICKS_PER_SECOND))));
        }

        ImGui.endTable();
    }

    public static void renderImGuiResourceTable(String name, Set<Map.Entry<ResourceType, Long>> entrySet) {
        ImGui.beginTable(name, 2);
        ImGui.tableSetupColumn("Resource");
        ImGui.tableSetupColumn("Amount");
        ImGui.tableHeadersRow();

        for (Map.Entry<ResourceType, Long> entry : entrySet) {
            ImGui.tableNextRow();
            ImGui.tableSetColumnIndex(0);
            ImGui.text(entry.getKey().name());
            ImGui.tableSetColumnIndex(1);
            ImGui.text(String.valueOf(entry.getValue()));
        }

        ImGui.endTable();
    }

    public static void setNextWindowPosCenter() {
        ImGui.setNextWindowPos(
                Gdx.graphics.getWidth() / 2f,
                Gdx.graphics.getHeight() / 2f,
                ImGuiCond.Appearing,
                0.5f,
                0.5f
        );
    }

    public static float distanceSq(float x1, float y1, float x2, float y2) {
        var xx = x1 - x2;
        var yy = y1 - y2;
        return xx * xx + yy * yy;
    }

    public static double angleBetween(PositionComponent p1, PositionComponent p2) {
        return Utils.angleBetween(p1.x, p1.y, p2.x, p2.y);
    }

    public static double angleBetween(float x1, float y1, float x2, float y2) {
        return MathUtils.atan2Deg360(y2 - y1, x2 - x1);
    }

    public static float distance(PositionComponent p1, PositionComponent p2) {
        return Utils.distance(p1.x, p1.y, p2.x, p2.y);
    }

    public static float distance(float x1, float y1, float x2, float y2) {
        return (float) Math.sqrt(distanceSq(x1, y1, x2, y2));
    }

    public static Vector2 tileToGamePos(int x, int y) {
        return new Vector2((x * GameConstants.TILE_WIDTH) + GameConstants.TILE_WIDTH_HALF, (y * GameConstants.TILE_HEIGHT) + GameConstants.TILE_HEIGHT_HALF);
    }

    public static float tileToGamePosX(int x) {
        return (x * GameConstants.TILE_WIDTH) + GameConstants.TILE_WIDTH_HALF;
    }

    public static float tileToGamePosY(int y) {
        return (y * GameConstants.TILE_HEIGHT) + GameConstants.TILE_HEIGHT_HALF;
    }

    public static Vector2i gameToTilePos(float x, float y) {
        return new Vector2i(gameToTilePosX(x), gameToTilePosY(y));
    }

    public static int gameToTilePosX(float x) {
        return (int) Math.floor(x / GameConstants.TILE_WIDTH);
    }

    public static int gameToTilePosY(float y) {
        return (int) Math.floor(y / GameConstants.TILE_HEIGHT);
    }

    public static AtlasManagerSystem.Texture getEnemyTexture(EnemyType enemyType) {
        return switch (enemyType) {
            case DRONE_1 -> AtlasManagerSystem.Texture.DRONE_1;
            case DRONE_2 -> AtlasManagerSystem.Texture.DRONE_2;
            case DRONE_3 -> AtlasManagerSystem.Texture.DRONE_3;
            case FOOD_BOT -> AtlasManagerSystem.Texture.FOOD_BOT;
            case ROBOT -> AtlasManagerSystem.Texture.ROBOT;
        };
    }

    public static int handleContextMenuKeys(
            int contextMenuOption,
            int contextMenuOptionsSize
    ) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            if (--contextMenuOption < 0) contextMenuOption = contextMenuOptionsSize - 1;
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            if (++contextMenuOption >= contextMenuOptionsSize) contextMenuOption = 0;
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
            return -1;

        return contextMenuOption;
    }

    public static void checkToken(ResourceToken token) {
        if (!(token instanceof ResourceTokenImpl))
            throw new GameException("Token substitution detected");

        if (token.consumed())
            throw new GameException("Can`t use consumed token");
    }

    public static String makeEnabledNodesString(boolean isInverted) {
        return isInverted ? "Select disabled Nodes:" : "Select enabled Nodes:";
    }

    private static final class NotificationColors {
        private static final ImVec4 GOOD_TYPE_COLOR = ImGui.colorConvertU32ToFloat4(0xFF39C44C);
        private static final ImVec4 BAD_TYPE_COLOR = ImGui.colorConvertU32ToFloat4(0xFF3030D7);
        private static final ImVec4 INFO_TYPE_COLOR = ImGui.colorConvertU32ToFloat4(0xFF30D7C0);
    }

    public static ImVec4 notificationTypeToColor(NotificationType type) {
        return switch (type) {
            case GOOD -> NotificationColors.GOOD_TYPE_COLOR;
            case BAD -> NotificationColors.BAD_TYPE_COLOR;
            case INFO -> NotificationColors.INFO_TYPE_COLOR;
        };
    }

    public static long makeId(String str, int id) {
        long hashPart = (long) (str != null ? str.hashCode() : 0) << 32;
        long idPart = id & 0xFFFFFFFFL; // Очищаем возможный знаковый битовый сдвиг для int
        return hashPart | idPart;
    }

    public static String makeImGuiId(String prefix, int id) {
        return prefix + "###" + prefix + id;
    }

    public static String makePositionString(int x, int y) {
        return "Position: " + x + " : " + y;
    }

    public static String makeConnectionName(StructureControlImpl node1, StructureControlImpl node2) {
        return node1.name() + " - " + node2.name();
    }

    public static boolean isInWorldBounds(int x, int y) {
        return !(x < 0 || x >= GameConstants.WORLD_WIDTH) && !(y < 0 || y >= GameConstants.WORLD_HEIGHT);
    }

    public static void checkPos(int x, int y) {
        if (x < 0 || x >= GameConstants.WORLD_WIDTH) throw new IllegalStateException("x out of bounds");
        if (y < 0 || y >= GameConstants.WORLD_HEIGHT) throw new IllegalStateException("y out of bounds");
    }

    public <T> T next(T[] values, int ordinal) {
        return values[(ordinal + 1) % values.length];
    }

    public static String toMonacoKind(ElementKind kind) {
        return switch (kind) {
            case PACKAGE, MODULE -> "Module";

            case ENUM -> "Enum";
            case CLASS -> "Class";
            case RECORD -> "Class"; // или "Struct", если хочешь визуально отличать

            case ANNOTATION_TYPE, INTERFACE -> "Interface";

            case ENUM_CONSTANT -> "EnumMember";
            case FIELD -> "Field";
            case PARAMETER, BINDING_VARIABLE, RESOURCE_VARIABLE, EXCEPTION_PARAMETER, LOCAL_VARIABLE -> "Variable";

            case METHOD -> "Method";
            case CONSTRUCTOR -> "Constructor";
            case STATIC_INIT, INSTANCE_INIT, OTHER -> "Text";

            case TYPE_PARAMETER -> "TypeParameter";
            case RECORD_COMPONENT -> "Property";

        };
    }

    public static StructureControlImpl castNetworkNode(StructureControl node) {
        if (node instanceof StructureControlImpl impl)
            return impl;
        throw new GameException("Cannot cast network node");
    }

    public static void checkPacket(NetworkPacket packet, int inventoryId) {
        if (packet instanceof ResourceTokenImpl token) {
            token.checkConsumed();

            if (token.inventoryId() != inventoryId)
                throw new GameException("Token does not belong to this inventory");
        }
    }

    public static void registerKryoSerializers(Kryo kryo) {
        ImmutableCollectionsSerializers.registerSerializers(kryo);
    }
}