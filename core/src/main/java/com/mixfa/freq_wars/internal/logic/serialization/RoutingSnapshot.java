package com.mixfa.freq_wars.internal.logic.serialization;

import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.model.RoutedResourceToken;
import com.mixfa.freq_wars.api.model.RoutingData;
import com.mixfa.freq_wars.api.network.RoutingSettings;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

import java.util.ArrayList;
import java.util.HashSet;

/** Persist names and cargo, never script closures, pooled requests or session-local token IDs. */
record RoutingSnapshot(Setting[] settings, Shipment[] shipments) {
    record Setting(int owner, boolean enabled, String selector) {}
    record Shipment(int owner, ResourceType type, long amount, int[] path, long flags) {}

    static RoutingSnapshot capture(NetworkModel model) {
        var settings = new ArrayList<Setting>();
        var shipments = new ArrayList<Shipment>();
        var seen = new HashSet<Long>();
        for (var node : model.getNodes()) {
            if (!node.isCloudStorage() && !Flags.isSerializable(node.entity)) continue;
            var config = node.routing();
            if (config.enabled() || !RoutingSettings.RESOURCE_DEMAND.equals(config.selector()))
                settings.add(new Setting(node.id(), config.enabled(), config.selector()));
            for (var request : node.structureComponent().transferRequestQueue) {
                if (request.packet instanceof RoutedResourceToken token && !token.consumed()
                        && token.inventoryId() == node.id() && seen.add(token.id()))
                    shipments.add(new Shipment(node.id(), token.resourceType(), token.amount(),
                            token.routingData().route(), request.flags));
            }
        }
        return new RoutingSnapshot(settings.toArray(Setting[]::new), shipments.toArray(Shipment[]::new));
    }

    boolean empty() {
        return settings.length == 0 && shipments.length == 0;
    }

    void validate(SerializationSupport pending, int coreId) {
        for (var setting : settings) {
            validateOwner(pending, coreId, setting.owner);
            if (setting.selector == null) throw new IllegalArgumentException("Missing routing selector");
        }
        for (var shipment : shipments) {
            validateOwner(pending, coreId, shipment.owner);
            if (shipment.amount <= 0 || shipment.type == null
                    || new RoutingData(shipment.path).findNext(shipment.owner).isEmpty())
                throw new IllegalArgumentException("Invalid routed shipment");
        }
    }

    private static void validateOwner(SerializationSupport pending, int coreId, int owner) {
        if (owner <= 0 || owner != coreId && !StructureComponent.mapper.has(pending.findById(owner)))
            throw new IllegalArgumentException("Invalid routing owner");
    }

    void restore(NetworkModel model) {
        for (var setting : settings) {
            var config = model.node(setting.owner).routing();
            config.setSelector(setting.selector);
            config.setEnabled(setting.enabled);
        }
        for (var shipment : shipments) {
            var owner = model.node(shipment.owner);
            var token = model.getTokens().createToken(shipment.type, owner.id(), shipment.amount);
            var routed = new RoutedResourceToken(new RoutingData(shipment.path), token);
            model.router().forward(owner, routed, shipment.flags);
        }
    }
}
