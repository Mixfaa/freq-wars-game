package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.ChannelData;
import com.mixfa.freq_wars.api.utils.Utils;

import java.util.*;

/**
 * A session-wide, read-only test and ranking of a reachable destination. Never send or consume packets here.
 */
@FunctionalInterface
public interface RoutingTargetSelector {
    boolean test(StructureControl source, StructureControl target, NetworkPacket packet);

    /** Maximum amount of {@code token} this selector allows sending to {@code target}. */
    default long maxTransferAmount(StructureControl source, StructureControl target, ResourceToken token) {
        return Long.MAX_VALUE;
    }

    default String displayName() {
        return getClass().getSimpleName();
    }

    static RoutingTargetSelector anyTarget() { return new AnyTarget(); }
    static RoutingTargetSelector healthy() { return new Healthy(); }
    static RoutingTargetSelector enabled() { return new Enabled(); }
    static RoutingTargetSelector cloudStorage() { return new CloudStorage(); }
    static RoutingTargetSelector requesting() { return new Requesting(); }
    static RoutingTargetSelector matchingChannel() { return new MatchingChannel(); }
    static ByChannel byChannel() { return new ByChannel(); }
    static RoutingTargetSelector fairDemand() { return new FairDemand(); }
    static RoutingTargetSelector byStructureType(StructureType structureType) { return new ByStructureType(structureType); }
    static FromList fromList() { return new FromList(); }
    static FromList fromList(Collection<Integer> targetIds) { return new FromList(targetIds); }
    static RoutingTargetSelector all(Iterable<RoutingTargetSelector> selectors) { return new AllOf(selectors); }
    static RoutingTargetSelector any(Iterable<RoutingTargetSelector> selectors) { return new AnyOf(selectors); }
    static RoutingTargetSelector excluding(RoutingTargetSelector delegate, Set<Integer> excludedIds) { return new Excluding(delegate, excludedIds); }

    static ByChannel byChannel(String... channels) {
        var set = new LinkedHashSet<String>();
        for (String channel : channels) {
            String normalized = ChannelData.normalizeChannel(channel);
            if (!normalized.isEmpty()) set.add(normalized);
        }
        return new ByChannel(set);
    }

    record AnyTarget() implements RoutingTargetSelector {
        @Override public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) { return true; }
        @Override public String displayName() { return "Any target"; }
    }

    record Healthy() implements RoutingTargetSelector {
        @Override public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) { return target.isHealthy(); }
        @Override public String displayName() { return "Healthy targets"; }
    }

    record Enabled() implements RoutingTargetSelector {
        @Override public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) { return target.isEnabled(); }
        @Override public String displayName() { return "Enabled targets"; }
    }

    record CloudStorage() implements RoutingTargetSelector {
        @Override public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) { return target.isCloudStorage(); }
        @Override public String displayName() { return "Cloud storage targets"; }
    }

    record Requesting() implements RoutingTargetSelector {
        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            if (!(Utils.unwrapPacket(packet) instanceof ResourceToken token)) return false;
            return target.isEnabled() && target.isHealthy()
                && DemandCalculator.directRequestedAmount(target, token.resourceType()) > 0;
        }

        @Override
        public long maxTransferAmount(StructureControl source, StructureControl target, ResourceToken token) {
            return DemandCalculator.directRequestedAmount(target, token.resourceType());
        }

        @Override
        public String displayName() {
            return "Requesting targets";
        }
    }

    /** Pub-Sub channel matching: targets subscribed to a channel published by {@code source}, respecting buffer priority. */
    record MatchingChannel() implements RoutingTargetSelector, RoutingTargetScorer {
        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            return ChannelRouting.matchesPublished(source, target, packet);
        }

        @Override
        public double score(StructureControl source, StructureControl target, NetworkPacket packet) {
            return ChannelRouting.priorityScore(target);
        }

        @Override
        public String displayName() {
            return "Matching channel (Pub-Sub)";
        }
    }

    /** Matches targets subscribed to any of the configured channels. */
    record ByChannel(Set<String> channels) implements RoutingTargetSelector, RoutingTargetScorer {
        public ByChannel { Objects.requireNonNull(channels, "channels"); }
        public ByChannel() { this(new LinkedHashSet<>()); }

        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            return ChannelRouting.matchesAny(source, target, packet, channels);
        }

        @Override
        public double score(StructureControl source, StructureControl target, NetworkPacket packet) {
            return ChannelRouting.priorityScore(target);
        }

        @Override
        public String displayName() {
            return channels.isEmpty()
                ? "By channel (none)"
                : "By channel: " + channels.stream().map(ch -> "#" + ch).collect(java.util.stream.Collectors.joining(", "));
        }
    }

    /** Factorio-style fair demand selector (pure read-only); pair with {@link RoutingObserver#recordDispatch()}. */
    record FairDemand() implements RoutingTargetSelector, RoutingTargetScorer {
        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            return FairDemandScorer.test(target, packet);
        }

        @Override
        public long maxTransferAmount(StructureControl source, StructureControl target, ResourceToken token) {
            return FairDemandScorer.acceptedAmount(target, token.resourceType());
        }

        @Override
        public double score(StructureControl source, StructureControl target, NetworkPacket packet) {
            return FairDemandScorer.score(target, packet);
        }

        @Override
        public String displayName() {
            return "Fair demand (rate & recency)";
        }
    }

    record ByStructureType(Set<StructureType> structureTypes) implements RoutingTargetSelector {
        public ByStructureType { Objects.requireNonNull(structureTypes, "structureTypes"); }
        public ByStructureType(StructureType structureType) { this(new HashSet<>(List.of(structureType))); }

        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            return structureTypes.contains(target.structureType());
        }

        @Override
        public String displayName() {
            return "Targets: " + structureTypes.stream()
                .map(Utils::formatEnumName)
                .collect(java.util.stream.Collectors.joining(", "));
        }
    }

    value record AnyOf(Iterable<RoutingTargetSelector> selectors) implements RoutingTargetSelector, RoutingTargetScorer {
        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            for (var selector : selectors)
                if (selector.test(source, target, packet)) return true;
            return false;
        }

        @Override
        public double score(StructureControl source, StructureControl target, NetworkPacket packet) {
            double best = Double.NEGATIVE_INFINITY;
            for (var selector : selectors) {
                if (selector.test(source, target, packet)) {
                    best = Math.max(best, RoutingTargetScorer.fromSelector(selector).score(source, target, packet));
                }
            }
            return best == Double.NEGATIVE_INFINITY ? 0.0 : best;
        }

        @Override
        public long maxTransferAmount(StructureControl source, StructureControl target, ResourceToken token) {
            long best = 0L;
            boolean matched = false;
            for (var selector : selectors) {
                if (selector.test(source, target, token)) {
                    matched = true;
                    best = Math.max(best, selector.maxTransferAmount(source, target, token));
                }
            }
            return matched ? best : Long.MAX_VALUE;
        }
    }

    value record AllOf(Iterable<RoutingTargetSelector> selectors) implements RoutingTargetSelector, RoutingTargetScorer {
        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            boolean any = false;
            for (var selector : selectors) {
                any = true;
                if (!selector.test(source, target, packet)) return false;
            }
            return any;
        }

        @Override
        public double score(StructureControl source, StructureControl target, NetworkPacket packet) {
            double total = 0.0;
            for (var selector : selectors) {
                total += RoutingTargetScorer.fromSelector(selector).score(source, target, packet);
            }
            return total;
        }

        @Override
        public long maxTransferAmount(StructureControl source, StructureControl target, ResourceToken token) {
            long limit = Long.MAX_VALUE;
            for (var selector : selectors) {
                limit = Math.min(limit, selector.maxTransferAmount(source, target, token));
            }
            return limit;
        }
    }

    /** Wraps a selector while skipping any target whose ID is in {@code excludedIds}. */
    value record Excluding(RoutingTargetSelector delegate, Set<Integer> excludedIds) implements RoutingTargetSelector, RoutingTargetScorer {
        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            return !excludedIds.contains(target.id()) && delegate.test(source, target, packet);
        }

        @Override
        public double score(StructureControl source, StructureControl target, NetworkPacket packet) {
            return RoutingTargetScorer.fromSelector(delegate).score(source, target, packet);
        }

        @Override
        public long maxTransferAmount(StructureControl source, StructureControl target, ResourceToken token) {
            return delegate.maxTransferAmount(source, target, token);
        }
    }

    /** Select only the target IDs checked in the routing editor. */
    record FromList(Set<Integer> targetIds) implements RoutingTargetSelector {
        public FromList { targetIds = Set.copyOf(targetIds); }
        public FromList() { this(Set.of()); }
        public FromList(Collection<Integer> targetIds) { this(new HashSet<>(targetIds)); }

        public FromList withTarget(int targetId, boolean selected) {
            var updated = new HashSet<>(targetIds);
            if (selected) updated.add(targetId);
            else updated.remove(targetId);
            return new FromList(updated);
        }

        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            return targetIds.contains(target.id());
        }

        @Override
        public String displayName() {
            return "From list (%d selected)".formatted(targetIds.size());
        }
    }
}
