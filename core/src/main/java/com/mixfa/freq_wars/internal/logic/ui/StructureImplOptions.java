package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.api.model.annotation.PacketHandlerCreator;
import com.mixfa.freq_wars.api.model.annotation.RegisterPacketHandler;
import com.mixfa.freq_wars.api.model.annotation.RegisterStructureCreator;
import org.apache.commons.lang3.StringUtils;
import org.reflections.Reflections;
import org.reflections.util.ConfigurationBuilder;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

public final class StructureImplOptions {
    private StructureImplOptions() {
    }

    public record DefaultImplOption(String text, Object creator) {
    }

    public enum Type {
        MINER, BIGMINER, PROCESSOR, STRUCTURE, TRANSMITTER, JAMMER, HEALER, RADAR
    }

    private static boolean isInitialized = false;
    private static final Map<Type, List<DefaultImplOption>> defaultImplementations = new HashMap<>() {{
        for (Type value : Type.values()) {
            put(value, new ArrayList<>());
        }
    }};
    private static final List<DefaultImplOption> packetHandlerImpls = new ArrayList<>();

    public static void registerCreator(String name, StructureCreators.Processor<?> creator) {
        defaultImplementations.get(Type.PROCESSOR).add(new DefaultImplOption(name, creator));
    }


    public static void registerCreator(String name, StructureCreators.SimpleStructure<?> creator) {
        defaultImplementations.get(Type.STRUCTURE).add(new DefaultImplOption(name, creator));

        packetHandlerImpls.add(new DefaultImplOption(name, creator));
    }


    public static void registerCreator(String name, StructureCreators.Jammer<?> creator) {
        defaultImplementations.get(Type.JAMMER).add(new DefaultImplOption(name, creator));

    }

    private static Set<Type> getStructureTypeByReturnType(Class<?> returnType) {
        if (returnType.isAssignableFrom(StructureCreators.SimpleStructure.class))
            return Set.of(
                    Type.MINER,
                    Type.STRUCTURE,
                    Type.TRANSMITTER,
                    Type.HEALER
            );
        if (returnType.isAssignableFrom(StructureCreators.Jammer.class))
            return Set.of(Type.JAMMER);

        if (returnType.isAssignableFrom(StructureCreators.Processor.class))
            return Set.of(Type.PROCESSOR);

        if (returnType.isAssignableFrom(StructureCreators.Radar.class))
            return Set.of(Type.RADAR);

        throw new RuntimeException("Unhandled returnType: " + returnType);
    }

    private static void initializeDefaultImpls() {
        var reflections = new Reflections(
                new ConfigurationBuilder()
                        .forPackages("com.mixfa.freq_wars.api.model.impls")
                        .addScanners(org.reflections.scanners.Scanners.MethodsAnnotated)
        );
        {
            var structCreators = reflections.getMethodsAnnotatedWith(RegisterStructureCreator.class);

            for (Method annotatedMethod : structCreators) {
                var params = annotatedMethod.getParameterTypes();
                if (params.length != 0)
                    continue;

                var returnType = annotatedMethod.getReturnType();

                if (!returnType.isInterface()) continue;

                if (!returnType.isAssignableFrom(StructureCreators.Processor.class) &&
                        !returnType.isAssignableFrom(StructureCreators.Jammer.class) &&
                        !returnType.isAssignableFrom(StructureCreators.SimpleStructure.class) &&
                        !returnType.isAssignableFrom(StructureCreators.Radar.class))
                    continue;

                var name = annotatedMethod.getAnnotation(RegisterStructureCreator.class).name();
                name = StringUtils.isBlank(name) ? annotatedMethod.getName() : name;

                try {
                    var creator = annotatedMethod.invoke(null);
                    var types = getStructureTypeByReturnType(returnType);

                    var implOption = new DefaultImplOption(name, creator);

                    for (var type : types) {
                        defaultImplementations.merge(type, new ArrayList<>(List.of(implOption)), (list, newList) -> {
                            list.addAll(newList);
                            return list;
                        });
                    }

                } catch (IllegalAccessException | InvocationTargetException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        {
            var packetHandlerCreators = reflections.getMethodsAnnotatedWith(RegisterPacketHandler.class);

            for (Method annotatedMethod : packetHandlerCreators) {
                var params = annotatedMethod.getParameterTypes();
                if (params.length != 0)
                    continue;

                var returnType = annotatedMethod.getReturnType();

                if (!returnType.isInterface() || !returnType.isAssignableFrom(PacketHandlerCreator.class)) continue;

                var name = annotatedMethod.getAnnotation(RegisterPacketHandler.class).name();
                name = StringUtils.isBlank(name) ? annotatedMethod.getName() : name;

                try {
                    var creator = annotatedMethod.invoke(null);

                    var implOption = new DefaultImplOption(name, creator);
                    packetHandlerImpls.add(implOption);
                } catch (IllegalAccessException | InvocationTargetException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    public static Map<Type, List<DefaultImplOption>> getDefaultImplementations() {
        if (!isInitialized) {
            initializeDefaultImpls();
            isInitialized = true;
        }
        return defaultImplementations;
    }

    public static List<DefaultImplOption> getPacketHandlerImpls() {
        if (!isInitialized) {
            initializeDefaultImpls();
            isInitialized = true;
        }
        return packetHandlerImpls;
    }

}