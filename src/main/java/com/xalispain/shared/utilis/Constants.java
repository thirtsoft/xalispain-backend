package com.xalispain.shared.utilis;

/**
 * Classe centralisée des constantes de l'application Xalispain.
 *
 * @author Wokite
 * @version 1.0
 */

public final class Constants {

    private Constants() {
        throw new UnsupportedOperationException(
            "Classe de constantes - ne pas instancier"
        );
    }

    public static final String DEFAULT_COUNTRY = "SEN";
    public static final String DEFAULT_DEVICE = "XOF";

    // ==========================================
    // CODE DES ROLES
    // ==========================================

    public static final String ROLE_ADMIN_PLATFORM = "ADMIN_PLATFORM";
    public static final String ROLE_ADMIN_MINISTER = "ADMIN_MINISTER";
    public static final String ROLE_ADMIN_ACADEMY = "ADMIN_ACADEMY";
    public static final String ROLE_PROPRIETAIRE_BOULANGERIE = "PROPRIETAIRE";


    // ==========================================
    // LIBELLE DES ROLES
    // ==========================================

    public static final String LIBELLE_ROLE_PROPRIETAIRE = "Role Propriétaire";


    // ==========================================
    // CODE ET LIBELLE DES CAISSES
    // ==========================================
    public static final String CODE_CAISSE_PRINCIPALE = "CAISSE-1";
    public static final String NOM_CAISSE_PRINCIPALE = "Caisse principale";
}
