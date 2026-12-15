package com.xalispain.utilisateur.domain.model;

import com.xalispain.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "action")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Action extends AuditableEntity {

    @Column(name = "code", nullable = false, unique = true, length = 80)
    private String code;

    @Column(name = "libelle", nullable = false, length = 120)
    private String libelle;

    @Column(name = "module", nullable = false, length = 50)
    private String module;

    @Enumerated(EnumType.STRING)
    @Column(name = "contexte", nullable = false, length = 20)
    private ContexteAction contexte;

    @Column(name = "active", nullable = false)
    private boolean active;
}
