package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.annotation.RegisterStructureCreator;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;
import org.apache.commons.lang3.StringUtils;
import org.reflections.Reflections;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

public class StructreCreateMenu implements RenderableMenu {
    private final SystemsContainer sc;
    private final int x;
    private final int y;
    private final Type type;
    private final List<DefaultImplOption> availiableImpls;
    private int implIndex = 0;


    private static boolean defaultImplsInitialized = false;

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

        throw new RuntimeException("Unhandled returnType: " + returnType);
    }

    private static void initialzeDefaultImpls() {
        var reflections = new Reflections("com.mixfa.freq_wars.api.model.impls", org.reflections.scanners.Scanners.MethodsAnnotated);
        var methods = reflections.getMethodsAnnotatedWith(RegisterStructureCreator.class);

        for (Method annotatedMethod : methods) {
            var params = annotatedMethod.getParameterTypes();
            if (params.length != 0)
                continue;

            var returnType = annotatedMethod.getReturnType();

            if (!returnType.isInterface()) continue;

            if (!returnType.isAssignableFrom(StructureCreators.Processor.class) && !returnType.isAssignableFrom(StructureCreators.Jammer.class) && !returnType.isAssignableFrom(StructureCreators.SimpleStructure.class))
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


    public StructreCreateMenu(SystemsContainer sc, int x, int y, Type type) {
        this.sc = sc;
        this.x = x;
        this.y = y;
        this.type = type;


        if (!defaultImplsInitialized) {
            initialzeDefaultImpls();
            defaultImplsInitialized = true;
        }

        this.availiableImpls = defaultImplementations.getOrDefault(type, List.of());
    }

    public enum Type {
        MINER, PROCESSOR, STRUCTURE, TRANSMITTER, JAMMER, HEALER
    }

    private record DefaultImplOption(String text, Object creator) {
    }

    private static final Map<Type, List<DefaultImplOption>> defaultImplementations = new HashMap<>();


    @Override
    public boolean render() {
        if (availiableImpls.isEmpty())
            return true;
        boolean close = false;

        implIndex = Utils.handleContextMenuKeys(implIndex, availiableImpls.size());
        if (implIndex == -1)
            return true;

        Utils.setNextWindowPosCenter();
        ImGui.begin("Structure creator menu", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

        int i = 0;
        for (DefaultImplOption availiableImpl : availiableImpls) {
            ImGui.selectable(availiableImpl.text, implIndex == i);
            ++i;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            close = true;
            try {
                var creator = availiableImpls.get(implIndex).creator;
                switch (type) {
                    case MINER -> GameCtx.instance().deployMiner(x, y,
                            (StructureCreators.SimpleStructure<? extends Structure>) creator);
                    case PROCESSOR -> GameCtx.instance().deployProcessor(x, y,
                            (StructureCreators.Processor<? extends Structure>) creator);
                    case STRUCTURE -> GameCtx.instance().deployStructure(x, y,
                            (StructureCreators.SimpleStructure<? extends Structure>) creator);
                    case TRANSMITTER ->
                            GameCtx.instance().deployTransmitter(x, y, (StructureCreators.SimpleStructure<? extends Structure>) creator);
                    case JAMMER ->
                            GameCtx.instance().deployJammer(x, y, (StructureCreators.Jammer<? extends Structure>) creator);
                    case HEALER ->
                            GameCtx.instance().deployHealer(x, y, (StructureCreators.SimpleStructure<? extends Structure>) creator);
                }
            } catch (Exception e) {
                sc.errorDisplay().displayError(e);
                e.printStackTrace();
            }
        }
        ImGui.end();

        return close || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);
    }
}