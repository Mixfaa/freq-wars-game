package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.network.RoutingObserver;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.*;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import imgui.ImGui;
import imgui.type.ImInt;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class NetworkDataEditMenuRendererTest {
    @Test
    void classifiesInlineAndTabbedNetworkDataCleanly() {
        assertTrue(NetworkDataEditMenuRenderer.isInlineData(new BooleanData("Enabled", null)));
        assertTrue(NetworkDataEditMenuRenderer.isInlineData(new NumberData("Limit", DefaultImpl.STOCK_LIMIT, 100)));
        assertTrue(NetworkDataEditMenuRenderer.isInlineData(new StringData("Note", null)));
        assertTrue(NetworkDataEditMenuRenderer.isInlineData(new WorkloadData("Workload", 1)));

        var channels = new ChannelData("Pub-Sub channels", DefaultImpl.CHANNEL_BUS);
        channels.addPublishChannel("fk1");
        channels.addSubscribeChannel("fk1");
        channels.setPriority(10);
        assertFalse(NetworkDataEditMenuRenderer.isInlineData(channels));
        assertEquals("Pub-Sub (1/1 p:10)", NetworkDataEditMenuRenderer.tabTitle(channels));

        var routing = new RoutingData("Packet routing", "routing.settings");
        routing.getRoutingSettings().predicates().add(PacketRoutingPredicate.notLocallyRequested());
        routing.getRoutingSettings().targetSelectors().add(RoutingTargetSelector.matchingChannel());
        routing.getRoutingSettings().targetSelectors().add(RoutingTargetSelector.fairDemand());
        assertFalse(NetworkDataEditMenuRenderer.isInlineData(routing));
        assertEquals("Routing (1p/2s)", NetworkDataEditMenuRenderer.tabTitle(routing));

        var resources = new ResourceData("Requested inputs", DefaultImpl.RECIPE_INPUTS, Set.of(ResourceType.PLATE, ResourceType.WIRE));
        assertFalse(NetworkDataEditMenuRenderer.isInlineData(resources));
        assertEquals("Requested (2)", NetworkDataEditMenuRenderer.tabTitle(resources));

        assertFalse(NetworkDataEditMenuRenderer.isInlineData(new ConnectionSelectData("Output ports")));
        assertEquals("Output ports", NetworkDataEditMenuRenderer.tabTitle(new ConnectionSelectData("Output ports")));

        assertFalse(NetworkDataEditMenuRenderer.isInlineData(new BalancingData("Balancing", 1)));
        assertEquals("Balancing", NetworkDataEditMenuRenderer.tabTitle(new BalancingData("Balancing", 1)));
    }

    @Test
    void rendersInlineTableAndComplexTabsWithoutErrors() {
        ImGui.createContext();
        CyberTheme.apply();
        try {
            var io = ImGui.getIO();
            io.setIniFilename(null);
            io.setDisplaySize(1024, 768);
            io.setDeltaTime(1f / 60f);
            io.getFonts().getTexDataAsRGBA32(new ImInt(), new ImInt());

            var entity = new Entity()
                .add(PositionComponent.entity(10, 10))
                .add(NameComponent.named("Test CPU"));
            var control = new StructureControlImpl(entity, null, null);
            var structComp = new StructureComponent(StructureType.PROCESSOR, control, null);
            entity.add(structComp);

            control.data().add(new BooleanData("Enabled", null));
            control.data().add(new NumberData("Request threshold", DefaultImpl.STOCK_LIMIT, 100));
            control.data().add(new StringData("Label", "custom.label"));
            control.data().add(new WorkloadData("Workload", 1));

            var channels = new ChannelData("Pub-Sub channels", DefaultImpl.CHANNEL_BUS);
            channels.addPublishChannel("fk1");
            channels.addSubscribeChannel("fk1");
            control.data().add(channels);

            var routing = new RoutingData("Packet routing", "routing.settings");
            routing.getRoutingSettings().predicates().add(PacketRoutingPredicate.notLocallyRequested());
            routing.getRoutingSettings().targetSelectors().add(RoutingTargetSelector.matchingChannel());
            routing.getRoutingSettings().observers().add(RoutingObserver.recordDispatch());
            control.data().add(routing);

            control.data().add(new ResourceData("Requested inputs", DefaultImpl.RECIPE_INPUTS, Set.of(ResourceType.PLATE, ResourceType.WIRE)));
            control.data().add(new ConnectionSelectData("Output ports"));
            control.data().add(new BalancingData("Balancing", 1));

            var renderer = new NetworkDataEditMenuRenderer(new CopypasteBuffer(new NotificationDisplay()), null);

            ImGui.newFrame();
            ImGui.setNextWindowSize(780, 600);
            ImGui.begin("Test Node");
            renderer.render(control);
            ImGui.end();
            ImGui.render();
            assertTrue(ImGui.getDrawData().getTotalVtxCount() > 0);
        } finally {
            ImGui.destroyContext();
        }
    }
}
