package com.mixfa.freq_wars.api.network;

import java.util.Objects;

/** Only controls originating routes. All structures forward packets already in transit. */
public final class RoutingSettings {
    public static final String CORE = "Core";
    public static final String STORAGE = "Storage";
    public static final String RESOURCE_DEMAND = "Resource demand";

    private boolean enabled;
    private String selector = RESOURCE_DEMAND;

    public boolean enabled() { return enabled; }
    public String selector() { return selector; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void setSelector(String selector) { this.selector = Objects.requireNonNull(selector); }
}
