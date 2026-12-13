package com.xalispain.shared.tenant;

import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Supplier;


@Component
public class BoulangerieUuidResolver implements Supplier<UUID> {

    @Override
    public UUID get() {
        UUID boulangerieUuid = BoulangerieContext.getBoulangerieUuid();

        if (boulangerieUuid == null) {
            throw new IllegalStateException(
                "BoulangerieContext non initialisé pour la requête courante."
            );
        }

        return boulangerieUuid;
    }
}
