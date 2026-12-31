package com.xalispain.utilisateur.application.external;

import com.xalispain.onboarding.application.external.MemberBoulangerExternalService;
import com.xalispain.utilisateur.application.service.MemberBoulangerService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class MemberBoulangerExternalServiceImpl
    implements MemberBoulangerExternalService {

    private final MemberBoulangerService memberBoulangerService;

    public MemberBoulangerExternalServiceImpl(
        MemberBoulangerService memberBoulangerService
    ) {
        this.memberBoulangerService = memberBoulangerService;
    }

    @Override
    @Transactional
    public void creerMembreBoulangerie(UUID utilisateurUuid, UUID boulangerieUuid, UUID roleUuid) {
        memberBoulangerService.creerMembreBoulangerie(utilisateurUuid, boulangerieUuid, roleUuid);
    }
}
