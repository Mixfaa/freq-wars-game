package com.mixfa.freq_wars.internal.logic.wire;

import com.carrotsearch.hppc.IntArrayDeque;
import com.carrotsearch.hppc.IntArrayList;
import com.carrotsearch.hppc.IntHashSet;
import com.mixfa.freq_wars.api.logic.Context;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.RoutedNetworkPacket;
import com.mixfa.freq_wars.api.model.RoutingData;
import com.mixfa.freq_wars.api.network.NetworkRouter;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.NetworkNodeGraph;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

