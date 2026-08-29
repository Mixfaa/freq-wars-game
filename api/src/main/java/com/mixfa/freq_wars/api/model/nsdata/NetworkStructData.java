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

    void setName(String name);

    @RequiredArgsConstructor
    enum DataType {
        NUMBER((name, id) -> new NumberData(name)),
        BOOLEAN((name, id) -> new BooleanData(name)),
        LIST((name, id) -> new ListData(name)),
        RESOURCE((name, id) -> new ResourceData(name)),
        STRING((name, id) -> new StringData(name)),
        CONNECTIONS((name, id) -> new ConnectionSelectData(name)),
        BALANCING(BalancingData::new);

        public final BiFunction<String, Integer, NetworkStructData> creator;
    }

    @Setter
    @AllArgsConstructor
    @ToString
    abstract class NetworkStructDataImpl implements NetworkStructData {
        private String name;

        @Override
        public String name() {
            return name;
        }
    }

    @Getter
    @Setter
    @ToString
    final class NumberData extends NetworkStructDataImpl implements NetworkStructData {
        private Number value = 0;

        public NumberData(String name) {
            super(name);
        }
    }

    @Getter
    @Setter
    @ToString
    class BooleanData extends NetworkStructDataImpl implements NetworkStructData {
        public boolean value;

        public BooleanData(String name) {
            super(name);
        }

        public BooleanData(String name, boolean value) {
            super(name);
            this.value = value;
        }
    }

    @Getter
    @ToString
    class ListData extends NetworkStructDataImpl implements NetworkStructData {
        private final Set<NetworkStructData> value = new HashSet<>();

        public ListData(String name) {
            super(name);
        }
    }

    @Getter
    @Setter
    @ToString
    class StringData extends NetworkStructDataImpl implements NetworkStructData {
        private String value;

        public StringData(String name) {
            super(name);
        }
    }

    @Getter
    @Setter
    @ToString
    class ResourceData extends NetworkStructDataImpl implements NetworkStructData {
        private Set<ResourceType> resourceTypes;

        public ResourceData(String name) {
            this(name, new HashSet<>());
        }

        public ResourceData(String name, Set<ResourceType> resourceTypes) {
            super(name);
            this.resourceTypes = new HashSet<>(resourceTypes);
        }
    }

    @Getter
    @ToString
    class ConnectionSelectData extends NetworkStructDataImpl implements NetworkStructData {
        @Setter
        private boolean isInverted = true;
        private final IntHashSet selectedConnections = new IntHashSet();

        public boolean isDisabled(StructureControl structure) {
            return !isEnabled(structure);
        }

        public boolean isEnabled(StructureControl structure) {
            return isInverted != selectedConnections.contains(structure.id());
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

        public ConnectionSelectData(String name) {
            super(name);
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
    class BalancingData extends NetworkStructDataImpl implements NetworkStructData {
        private final Map<ResourceType, PortObjectMap<Float>> table = new HashMap<>();
        private final int structId;

        public BalancingData(String name, int structId) {
            super(name);
            this.structId = structId;

            for (ResourceType type : ResourceType.VALUES)
                table.put(type, GameCtx.instance().createPortObjectMap(structId));
        }
    }
}