package com.mixfa.freq_wars.api.nsdata;

import com.carrotsearch.hppc.IntHashSet;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.api.utils.Utils;
import com.mixfa.freq_wars.api.network.StructureControl;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.lang3.function.TriFunction;

import java.util.*;
import java.util.stream.Collectors;

public interface NetworkStructData {
    String name();

    String tag();

    void setTag(String tag);

    void setName(String name);

    @RequiredArgsConstructor
    enum DataType {
        NUMBER((name, tag, _) -> new NumberData(name, tag)),
        BOOLEAN((name, tag, _) -> new BooleanData(name, tag)),
        RESOURCE((name, tag, _) -> new ResourceData(name, tag)),
        STRING((name, tag, _) -> new StringData(name, tag)),
        CONNECTIONS((name, tag, _) -> new ConnectionSelectData(name, tag)),
        BALANCING(BalancingData::new),
        ROUTING((name, tag, _) -> new RoutingData(name, tag)),
        CHANNEL((name, tag, _) -> new ChannelData(name, tag)),;

        // name, tag, structId
        public final TriFunction<String, String, Integer, NetworkStructData> creator;
    }

    @Setter
    @AllArgsConstructor
    @ToString
    abstract class NetworkStructDataImpl implements NetworkStructData {
        private String name;
        private String tag;

        public NetworkStructDataImpl(String name) {
            this.name = name;
            this.tag = "no-tag-" + name;
        }

        @Override
        public String name() {
            return name;
        }

        @Override
        public String tag() {
            return tag;
        }
    }

    @Getter
    @Setter
    @ToString
    final class NumberData extends NetworkStructDataImpl implements NetworkStructData, Copyable<NumberData> {
        private Number value = 0;

        public NumberData(String name, String tag, Number value) {
            super(name, tag);
            this.value = value;
        }

        public NumberData(String name) {
            super(name);
        }

        public NumberData(String name, String tag) {
            super(name, tag);
        }

        @Override
        public void copyTo(NumberData dst) {
            dst.value = value;
            dst.setTag(tag());
        }

    }

    @Getter
    @Setter
    @ToString
    class BooleanData extends NetworkStructDataImpl implements NetworkStructData, Copyable<BooleanData> {
        public boolean value;

        public BooleanData(String name, String tag, boolean value) {
            super(name, tag);
            this.value = value;
        }

        public BooleanData(String name) {
            super(name);
        }

        public BooleanData(String name, String tag) {
            super(name, tag);
        }

        public BooleanData(String name, boolean value) {
            super(name);
            this.value = value;
        }

        @Override
        public void copyTo(BooleanData dst) {
            dst.value = value;
            dst.setTag(tag());
        }

    }

    @Getter
    @Setter
    @ToString
    class StringData extends NetworkStructDataImpl implements NetworkStructData, Copyable<StringData> {
        private String value;

        public StringData(String name) {
            super(name);
        }

        public StringData(String name, String tag) {
            super(name, tag);
        }

        public StringData(String name, String tag, String value) {
            super(name, tag);
            this.value = value;
        }

        @Override
        public void copyTo(StringData dst) {
            dst.value = value;
            dst.setTag(tag());
        }

    }

    @Getter
    @Setter
    @ToString
    class ResourceData extends NetworkStructDataImpl implements NetworkStructData, Copyable<ResourceData> {
        private Set<ResourceType> resourceTypes;
        private Map<ResourceType, Double> rates = new HashMap<>();

        public ResourceData(String name) {
            this(name, new HashSet<>());
        }

        public ResourceData(String name, String tag) {
            this(name, tag, new HashSet<>());
        }

        public ResourceData(String name, String tag, Set<ResourceType> resourceTypes) {
            super(name, tag);
            this.resourceTypes = new HashSet<>(resourceTypes);
        }

        public ResourceData(String name, Set<ResourceType> resourceTypes) {
            super(name);
            this.resourceTypes = new HashSet<>(resourceTypes);
        }

        public Map<ResourceType, Double> rates() {
            if (rates == null) rates = new HashMap<>();
            return rates;
        }

        public double rateOf(ResourceType type) {
            return rates == null ? 0.0 : rates.getOrDefault(type, 0.0);
        }

        public void setRate(ResourceType type, double rate) {
            if (rate > 0.0) rates().put(type, rate);
            else if (rates != null) rates.remove(type);
        }

        public static double rateOf(StructureControl ctrl, ResourceType type) {
            double total = 0.0;
            for (var datum : ctrl.data()) {
                if (datum instanceof ResourceData rd) {
                    total += rd.rateOf(type);
                }
            }
            return total;
        }

        @Override
        public void copyTo(ResourceData dst) {
            if (dst == this) return;
            dst.resourceTypes.clear();
            dst.resourceTypes.addAll(resourceTypes);
            dst.rates().clear();
            if (rates != null) dst.rates().putAll(rates);
            dst.setTag(tag());
        }

    }

    @Getter
    @ToString
    class ConnectionSelectData extends NetworkStructDataImpl implements NetworkStructData, Copyable<ConnectionSelectData>, ConnectionsDependent {
        @Setter
        private boolean isInverted = true;
        private final IntHashSet selectedConnections = new IntHashSet();

        public ConnectionSelectData(String name) {
            super(name);
        }

        public ConnectionSelectData(String name, String tag) {
            super(name, tag);
        }

        public ConnectionSelectData(String name, String tag, boolean isInverted, IntHashSet selectedConnections) {
            super(name, tag);
            this.isInverted = isInverted;
            this.selectedConnections.addAll(selectedConnections);
        }

        public boolean isDisabled(StructureControl structure) {
            return !isEnabled(structure);
        }

        public boolean isEnabled(StructureControl structure) {
            return isInverted != selectedConnections.contains(structure.id());
        }

        @Override
        public void copyTo(ConnectionSelectData dst) {
            if (dst == this) return;
            dst.isInverted = isInverted;
            dst.selectedConnections.clear();
            dst.selectedConnections.addAll(selectedConnections);
            dst.setTag(tag());
        }


        @Override
        public void updateConnections(int[] connections) {
            selectedConnections.removeAll(it -> Utils.arrayNotContains(connections, it));
        }

        public static final class AllEnabled extends ConnectionSelectData {
            public static final AllEnabled instance = new AllEnabled("all enabled");

            private AllEnabled(String name) {
                super(name);
            }

            @Override
            public boolean isDisabled(StructureControl structure) {
                return false;
            }

            @Override
            public boolean isEnabled(StructureControl structure) {
                return true;
            }
        }
    }

    @Getter
    @ToString
    class WorkloadData extends NetworkStructDataImpl implements NetworkStructData {
        private final int structId;

        public float load() {
            return GameCtx.instance().getWorkloadProvider().loadOf(structId);
        }

        public WorkloadData(String name, int structId) {
            super(name);
            this.structId = structId;
        }
    }

    @Getter
    @ToString
    class BalancingData extends NetworkStructDataImpl implements NetworkStructData, Copyable<BalancingData>, ConnectionsDependent {
        private final Map<ResourceType, PortObjectMap<Float>> table = new HashMap<>();

        public BalancingData(String name, int structId) {
            this(name, "balancing-data-tag", structId);
        }

        public BalancingData(BalancingData other) {
            this(other.name(), other.tag(), 0);
            other.copyTo(this);
        }

        public BalancingData(String name, String tag, int structId) {
            super(name, tag);

            for (ResourceType type : ResourceType.VALUES)
                table.put(type, new PortObjectMapImpl<>());
        }

        @Override
        public void copyTo(BalancingData dst) {
            if (dst == this) return;
            table.forEach((type, shares) -> {
                PortObjectMap<Float> target = dst.table.get(type);
                if (target != null) shares.copyTo(target);
            });
            dst.setTag(tag());
        }

        @Override
        public void updateConnections(int[] connections) {
            for (PortObjectMap<Float> value : table.values())
                value.updateConnections(connections);
        }
    }

    @Getter
    @ToString
    class RoutingData extends NetworkStructDataImpl implements NetworkStructData, Copyable<RoutingData> {
        private final RoutingSettings routingSettings = new RoutingSettings();

        public RoutingData(String name, String tag) {
            super(name, tag);
        }

        public RoutingData(RoutingData other) {
            this(other.name(), other.tag());
            other.copyTo(this);
        }

        @Override
        public void copyTo(RoutingData dst) {
            if (dst == this) return;
            dst.setTag(tag());
            routingSettings.copyTo(dst.routingSettings);
        }

    }

    /** Pub-Sub channel membership and priority tier. */
    @Getter
    @ToString
    class ChannelData extends NetworkStructDataImpl implements NetworkStructData, Copyable<ChannelData> {
        private final Set<String> publishChannels = new LinkedHashSet<>();
        private final Set<String> subscribeChannels = new LinkedHashSet<>();
        @Setter
        private int priority = 0;

        public ChannelData(String name) {
            super(name);
        }

        public ChannelData(String name, String tag) {
            super(name, tag);
        }

        public ChannelData(ChannelData other) {
            this(other.name(), other.tag());
            other.copyTo(this);
        }

        public static String normalizeChannel(String channel) {
            if (channel == null) return "";
            String trimmed = channel.trim();
            while (trimmed.startsWith("#")) trimmed = trimmed.substring(1).trim();
            return trimmed;
        }

        public boolean addPublishChannel(String channel) {
            String normalized = normalizeChannel(channel);
            return !normalized.isEmpty() && publishChannels.add(normalized);
        }

        public boolean addSubscribeChannel(String channel) {
            String normalized = normalizeChannel(channel);
            return !normalized.isEmpty() && subscribeChannels.add(normalized);
        }

        @Override
        public void copyTo(ChannelData dst) {
            if (dst == this) return;
            dst.setTag(tag());
            dst.priority = priority;
            dst.publishChannels.clear();
            dst.publishChannels.addAll(publishChannels);
            dst.subscribeChannels.clear();
            dst.subscribeChannels.addAll(subscribeChannels);
        }
    }
}
