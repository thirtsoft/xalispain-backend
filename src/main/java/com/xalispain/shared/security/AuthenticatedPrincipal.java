package com.xalispain.shared.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;

public record AuthenticatedPrincipal(AuthenticatedUser user) implements UserDetails {

    @Serial
    private static final long serialVersionUID = 1L;

    public UUID getUtilisateurUuid() {
        return user.utilisateurUuid();
    }

    public UUID getBoulangerieUuid() {
        return user.boulangerieUuid();
    }

    public String getRole() {
        return user.role();
    }

    public Set<String> getPermissions() {
        return user.permissions();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return user.permissions()
            .stream()
            .map(permission ->
                (GrantedAuthority) () -> permission)
            .toList();
    }

    @Override
    public String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return user.utilisateurUuid().toString();
    }
}
