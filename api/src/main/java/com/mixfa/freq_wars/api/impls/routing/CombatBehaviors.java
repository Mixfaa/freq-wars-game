package com.mixfa.freq_wars.api.impls.routing;

import com.mixfa.freq_wars.api.control.jammer.JammerControlUnit;
import com.mixfa.freq_wars.api.control.radar.RadarEvent;
import com.mixfa.freq_wars.api.control.radar.RadarTarget;
import com.mixfa.freq_wars.api.core.Behavior;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.utils.Utils;

import static com.mixfa.freq_wars.api.enumeration.StructureType.JAMMER;
import static com.mixfa.freq_wars.api.network.PacketReceivedResult.PROCESSED;
import static com.mixfa.freq_wars.api.network.PacketReceivedResult.SKIPPED;

/** Built-in combat, radar, and passive storage structure behaviors. */
public final class CombatBehaviors {
    private CombatBehaviors() {
    }

    // These services run in the health and damage systems and only need an inventory.
    public enum Service implements Structure {
        REPAIR, AREA_DAMAGE
    }

    public static final class LocalStorage implements Structure {
    }

    public static final class RadarBroadcaster implements Behavior {
        public RadarBroadcaster(StructureControl ctrl) {
            ResourceRouter.outputs(ctrl);
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl ctrl, NetworkPacket packet, StructureControl source, long flags) {
            if (!(packet instanceof RadarEvent) || !ctrl.isEnabled()) return SKIPPED;
            var selected = ResourceRouter.outputs(ctrl);
            for (var port : ctrl.ports().outputs())
                if (port.structureType() == JAMMER && ResourceRouter.eligible(port, source, selected))
                    ctrl.queueSend(port, packet, flags);
            return PROCESSED;
        }
    }

    public static final class NearestTargetJammer implements Behavior {
        private final JammerControlUnit jcu;

        public NearestTargetJammer(JammerControlUnit jcu) {
            this.jcu = jcu;
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl ctrl, NetworkPacket packet, StructureControl source, long flags) {
            if (!(packet instanceof RadarEvent.TargetsEvent event) || !jcu.isEnabled()) return SKIPPED;
            float x = ctrl.x() * GameConstants.TILE_WIDTH + GameConstants.TILE_WIDTH_HALF;
            float y = ctrl.y() * GameConstants.TILE_HEIGHT + GameConstants.TILE_HEIGHT_HALF;
            RadarTarget nearest = null;
            float best = Float.MAX_VALUE;
            for (var target : event.targets) {
                float distance = Utils.distanceSq(x, y, target.posX(), target.posY());
                if (distance < best) {
                    best = distance;
                    nearest = target;
                }
            }
            if (nearest != null) jcu.targetTo(nearest.posX(), nearest.posY());
            return PROCESSED;
        }
    }
}
