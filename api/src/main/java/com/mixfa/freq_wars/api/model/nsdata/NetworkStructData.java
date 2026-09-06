package com.mixfa.freq_wars.api.model.nsdata;

import com.carrotsearch.hppc.IntHashSet;
import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import lombok.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;

public interface NetworkStructData {
    String name();

    String tag();

    void setTag(String tag);

    void setName(String name);

    @RequiredArgsConstructor
    enum DataType {
        NUMBER((name, _) -> new NumberData(name)),
        BOOLEAN((name, _) -> new BooleanData(name)),
        RESOURCE((name, _) -> new ResourceData(name)),
        STRING((name, _) -> new StringData(name)),
        CONNECTIONS((name, _) -> new ConnectionSelectData(name)),
        BALANCING(BalancingData::new);

        public final BiFunction<String, Integer, NetworkStructData> creator;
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

        public ResourceData(String name) {
            this(name, new HashSet<>());
        }

        public ResourceData(String name, String tag, Set<ResourceType> resourceTypes) {
            super(name, tag);
            this.resourceTypes = resourceTypes;
        }

        public ResourceData(String name, Set<ResourceType> resourceTypes) {
            super(name);
            this.resourceTypes = new HashSet<>(resourceTypes);
        }

        @Override
        public void copyTo(ResourceData dst) {
            dst.resourceTypes.addAll(resourceTypes);
        }
    }

    @Getter
    @ToString
    class ConnectionSelectData extends NetworkStructDataImpl implements NetworkStructData, Copyable<ConnectionSelectData> {
        @Setter
        private boolean isInverted = true;
        private final IntHashSet selectedConnections = new IntHashSet();

        public ConnectionSelectData(String name) {
            super(name);
        }

        public ConnectionSelectData(String name, String tag) {
            super(name, tag);
        }

        public boolean isDisabled(StructureControl structure) {
            return !isEnabled(structure);
        }

        public boolean isEnabled(StructureControl structure) {
            return isInverted != selectedConnections.contains(structure.id());
        }

        @Override
        public void copyTo(ConnectionSelectData dst) {
            dst.isInverted = isInverted;
            dst.selectedConnections.clear();
            dst.selectedConnections.addAll(selectedConnections);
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
    class BalancingData extends NetworkStructDataImpl implements NetworkStructData, Copyable<BalancingData> {
        private final Map<ResourceType, PortObjectMap<Float>> table = new HashMap<>();

        public BalancingData(String name, int structId) {
            this(name, "balancing-data-tag", structId);
        }

        public BalancingData(String name, String tag, int structId) {
            super(name, tag);

            for (ResourceType type : ResourceType.VALUES)
                table.put(type, GameCtx.instance().createPortObjectMap(structId));
        }

        @Override
        public void copyTo(BalancingData dst) {
            dst.table.clear();
            dst.table.putAll(table);
        }
    }
}