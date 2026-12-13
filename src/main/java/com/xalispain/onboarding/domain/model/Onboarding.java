package com.xalispain.onboarding.domain.model;

import com.xalispain.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "onboarding",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_onboarding_utilisateur_uuid",
            columnNames = "utilisateur_uuid"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Onboarding extends AuditableEntity {

    @Column(name = "boulangerie_uuid", nullable = false, updatable = false)
    private UUID boulangerieUuid;

    @Column(name = "utilisateur_uuid", nullable = false, updatable = false)
    private UUID utilisateurUuid;

    @Column(name = "role_uuid")
    private UUID roleUuid;

    @Column(name = "nom_boulangerie", length = 150)
    private String nomBoulangerie;

    @Column(name = "telephone_boulangerie", length = 30)
    private String telephoneBoulangerie;

    @Column(name = "email_boulangerie", length = 180)
    private String emailBoulangerie;

    @Column(name = "adresse_boulangerie", length = 255)
    private String adresseBoulangerie;

    @Column(name = "plan_uuid")
    private UUID planUuid;

    @Enumerated(EnumType.STRING)
    @Column(name = "onboarding_status", nullable = false, length = 20)
    private OnboardingStatus onboardingStatus = OnboardingStatus.EN_COURS;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_step", nullable = false, length = 50)
    private OnboardingStepCode currentStep = OnboardingStepCode.CHOIX_ROLE;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "last_activity_at", nullable = false)
    private Instant lastActivityAt;

    @Column(name = "error_code", length = 100)
    private String errorCode;

    @Column(name = "error_message", length = 500)
    private String errorMessage;
}
