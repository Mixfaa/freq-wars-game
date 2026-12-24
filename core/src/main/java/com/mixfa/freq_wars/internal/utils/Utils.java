package com.mixfa.freq_wars.internal.utils;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.serializers.ImmutableCollectionsSerializers;
import com.google.common.graph.Network;
import com.mixfa.freq_wars.api.*;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.RoutedNetworkPacket;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitComponent;
import com.mixfa.freq_wars.internal.logic.core.impl.GameImpl;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.resource.ResourceTokenImpl;

import javax.lang.model.element.ElementKind;
import java.util.Optional;
import java.util.logging.Level;

public class Utils {
    private Utils() {
    }

    public static void dispatchException(Exception ex, Entity ent) {
        GameCtx.logger().logException(ex);
        GameImpl.castCurrent().gameEvents().publish(new GameEvent.ExceptionOccurred(ex, Optional.ofNullable(ent)));
    }

    public static boolean checkHealthAndResourceConsumer(
            HealthComponent hc,
            ResourceConsumerComponent rcc) {
        var working = hc.isWorking();
        var fullOfResource = rcc.tryConsumeResources();

        return working && fullOfResource;
    }

    public static boolean isControlUnitEnabled(Entity entity) {
        var cmp = ControlUnitComponent.mapper.get(entity);
        if (cmp == null) return true;

        return cmp.isEnabledData.value && !cmp.powerLost;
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

    public static void checkToken(ResourceToken token) {
        ResourceTokenImpl.unwrap(token).checkConsumed();
    }

    public static String makeEnabledNodesString(boolean isInverted) {
        return isInverted ? "Select disabled Nodes:" : "Select enabled Nodes:";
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

    public static NetworkPacket unwrapPacket(NetworkPacket packet) {
        if (packet instanceof RoutedNetworkPacket<?> routed)
            return routed.packet();
        return packet  ;
    }

    public static StructureControlImpl castNetworkNode(StructureControl node) {
        if (node instanceof StructureControlImpl impl)
            return impl;
        throw new GameException("Cannot cast network node");
    }

    public static void checkPacket(NetworkPacket packet, int inventoryId) {
        if (packet instanceof ResourceToken resource) {
            var token = ResourceTokenImpl.unwrap(resource);
            token.checkConsumed();

            if (token.inventoryId() != inventoryId)
                throw new GameException("Token does not belong to this inventory");
        }
    }

    public static void registerKryoSerializers(Kryo kryo) {
        ImmutableCollectionsSerializers.registerSerializers(kryo);
    }
}
