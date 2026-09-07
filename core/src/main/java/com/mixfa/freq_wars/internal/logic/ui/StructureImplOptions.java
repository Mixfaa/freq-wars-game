package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.api.model.control.PacketHandler;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.api.model.impls.DefaultImpl;
import lombok.Getter;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public final class StructureImplOptions {
    private StructureImplOptions() {
    }

    public record DefaultImplOption(String text, Object creator) {
        @Override
        public boolean equals(Object o) {
            if (!(o instanceof DefaultImplOption that)) return false;

            return text.equals(that.text);
        }

        @Override
        public int hashCode() {
            return text.hashCode();
        }
    }

    public enum Type {
        MINER,
        BIGMINER,
        PROCESSOR,
        STRUCTURE,
        TRANSMITTER,
        JAMMER,
        PORTABLE_JAMMER,
        HEALER,
        RADAR
    }

    private static boolean isInitialized = false;
    private static final Map<Type, Set<DefaultImplOption>> defaultImplementations = new HashMap<>() {{
        for (Type value : Type.values()) {
            put(value, new HashSet<>());
        }
    }};

    @Getter
    private static final Set<DefaultImplOption> packetHandlerCreators = new HashSet<>();

    public static void registerPacketHandlerCreator(String name, Function<StructureControl, PacketHandler> packetHandlerCreator) {
        packetHandlerCreators.add(new DefaultImplOption(name, packetHandlerCreator));
    }

    public static void registerCreator(String name, StructureCreators.SimpleStructure<?> creator) {
        var implOption = new DefaultImplOption(name, creator);
        defaultImplementations.get(Type.STRUCTURE).add(implOption);
        defaultImplementations.get(Type.HEALER).add(implOption);
        defaultImplementations.get(Type.MINER).add(implOption);
        defaultImplementations.get(Type.BIGMINER).add(implOption);
        defaultImplementations.get(Type.PORTABLE_JAMMER).add(implOption);

        StructureCreators.Processor<?> processorCreator = (arg1, _) -> creator.create(arg1);
        StructureCreators.Radar<?> radarCreator = (arg1, _) -> creator.create(arg1);
        StructureCreators.Jammer<?> jammerCreator = (arg1, _) -> creator.create(arg1);

        registerCreator(name, processorCreator);
        registerCreator(name, radarCreator);
        registerCreator(name, jammerCreator);
    }

    public static void registerCreator(String name, StructureCreators.Processor<?> creator) {
        defaultImplementations.get(Type.PROCESSOR).add(new DefaultImplOption(name, creator));

    }

    public static void registerCreator(String name, StructureCreators.Radar<?> creator) {
        defaultImplementations.get(Type.RADAR).add(new DefaultImplOption(name, creator));
    }

    public static void registerCreator(String name, StructureCreators.Jammer<?> creator) {
        defaultImplementations.get(Type.JAMMER).add(new DefaultImplOption(name, creator));
    }


    private static void initializeDefaultImpls() {
        DefaultImpl.init();
    }

    public static Map<Type, Set<DefaultImplOption>> getDefaultImplementations() {
        if (!isInitialized) {
            initializeDefaultImpls();
            isInitialized = true;
        }
        return defaultImplementations;
    }
}