package com.mixfa.freq_wars.api.logic;

import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.RecoverableAction;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.RoutedNetworkPacket;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;

import java.util.List;

public interface Terminators {
    private static NetworkStructData.ConnectionSelectData getOrAllEnabled(Context context) {
        return context.control().findFirstDataOfClassOr(NetworkStructData.ConnectionSelectData.class, NetworkStructData.ConnectionSelectData.AllEnabled.instance);
    }

    final class CircleSender implements BiFunctionToConsumer<ResourceToken, ResourceToken> {
        private int index = 0;

        @Override
        public ResourceToken apply(ResourceToken token, Context context) {
            var selectedPorts = context.control().findFirstDataOfClassOr(NetworkStructData.ConnectionSelectData.class, NetworkStructData.ConnectionSelectData.AllEnabled.instance);

            var structControl = context.control();
            var ports = structControl.ports().outputs();

            int size = ports.size();
            if (size == 0)
                return token;

            for (int i = 0; i < size; i++) {
                var targetPort = ports.get(index);
                index = (index + 1) % size;
                if (!selectedPorts.isDisabled(targetPort)) {
                    structControl.queueSend(targetPort, token, 0);
                    return null;
                }
            }
            return token;
        }
    }

   final class RoutedPacketSender<T extends NetworkPacket> implements BiFunctionToConsumer<RoutedNetworkPacket<T>, RoutedNetworkPacket<T>> {
        @Override
        public RoutedNetworkPacket<T> apply(RoutedNetworkPacket<T> routedNetworkPacket, Context context) {
            var control = context.control();
            var ports = control.ports();

            var nextNode = routedNetworkPacket.routingData().findNext(
                control.id(),
                ports
            );

            var enabledOutputs = getOrAllEnabled(context);
            if (nextNode.isPresent() && enabledOutputs.isEnabled(nextNode.get())) {
                control.queueSend(nextNode.get(), routedNetworkPacket, 0);
                return null;
            }
            return routedNetworkPacket;
        }
    }

    final class FirstPortSender implements BiFunctionToConsumer<ResourceToken, ResourceToken> {
        public static final FirstPortSender instance = new FirstPortSender();

        private FirstPortSender() {
        }

        @Override
        public ResourceToken apply(ResourceToken token, Context context) {
            var ports = context.control().ports().outputs();
            var enabledOutputs = getOrAllEnabled(context);

            for (StructureControl port : ports) {
                if (enabledOutputs.isDisabled(port)) continue;

                context.control().queueSend(port, token, 0);
                return null;
            }

            return token;
        }
    }

    final class BalancingSender implements BiFunctionToConsumer<ResourceToken, ResourceToken> {
        public static final BalancingSender instance = new BalancingSender();

        private BalancingSender() {
        }

        @Override
        public ResourceToken apply(ResourceToken token, Context context) {
            var structControl = context.control();
            var ports = structControl.ports().outputs();

            var balancingData = structControl.findFirstDataOfClass(NetworkStructData.BalancingData.class);
            if (balancingData == null) {
                GameCtx.instance().addNotification(structControl, "Balancing data not found",
                    "Add balancing data to " + structControl.name() + " (#" + structControl.id() + ")",
                    NotificationType.BAD, List.of(new RecoverableAction("Add balancing data", () -> {
                        if (structControl.findFirstDataOfClass(NetworkStructData.BalancingData.class) == null)
                            structControl.data().add(new NetworkStructData.BalancingData("Balancing data", structControl.id()));
                    })));
                return token;
            }

            var table = balancingData.getTable();

            var balancing = table.get(token.resourceType());
            if (balancing == null)
                return token;

            var initialAmount = token.amount();

            for (var cursor : balancing) {
                if (token.consumed()) return null;

                var key = cursor.key;
                var value = cursor.value;

                if (value < .01f || value > 1.f)
                    continue;

                long share = (long) (initialAmount * value) - 1;
                if (share <= 0) continue;

                var port = ports.findById(key);
                if (port != null) structControl.queueSend(port, token.take(share), 0);
            }

            return token.consumed() ? null : token;
        }
    }

    final class PutToStorage implements BiFunctionToConsumer<ResourceToken, ResourceToken> {
        public static final PutToStorage instance = new PutToStorage();


        @Override
        public ResourceToken apply(ResourceToken token, Context context) {
            context.control().putToken(token);
            return null;
        }
    }

    static CircleSender circleSender() {
        return new CircleSender();
    }

    static PutToStorage putToStorage() {
        return PutToStorage.instance;
    }

    static BalancingSender balancingSender() {
        return BalancingSender.instance;
    }

    static FirstPortSender firstPortSender() {
        return FirstPortSender.instance;
    }
}
