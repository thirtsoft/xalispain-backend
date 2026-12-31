package com.xalispain.shared.utilis;

import java.util.Locale;
import java.util.UUID;

public final class StringUtils {

    private StringUtils() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public static String normaliserNullable(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isBlank() ? null : normalized;
    }

    public static String normaliserEmail(String email) {
        if (isBlank(email)) {
            return null;
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public static String normaliserChamps(String value) {
        return value == null || value.isBlank()
            ? null : value.trim();
    }

    public static String valeurOuInconnu(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return "Utilisateur";
        }
        return valeur.trim();
    }

    public static UUID parseUuid(Object value) {
        return value == null
            ? null
            : UUID.fromString(value.toString());
    }
}
