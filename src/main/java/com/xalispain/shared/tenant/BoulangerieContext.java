package com.xalispain.shared.tenant;

import java.util.UUID;

public final class BoulangerieContext {

    private static final ThreadLocal<UUID> CURRENT_BOULANGERIE = new ThreadLocal<>();

    private BoulangerieContext() {
    }

    public static void setBoulangerieUuid(UUID boulangerieUuid) {
        CURRENT_BOULANGERIE.set(boulangerieUuid);
    }

    public static UUID getBoulangerieUuid() {
        return CURRENT_BOULANGERIE.get();
    }

    public static void clear() {
        CURRENT_BOULANGERIE.remove();
    }
}
