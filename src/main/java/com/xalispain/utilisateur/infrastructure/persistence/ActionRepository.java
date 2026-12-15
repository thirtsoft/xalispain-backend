package com.xalispain.utilisateur.infrastructure.persistence;

import com.xalispain.utilisateur.domain.model.Action;
import com.xalispain.utilisateur.domain.model.ContexteAction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ActionRepository extends JpaRepository<Action, Long> {

    Optional<Action> findByUuid(UUID uuid);

    Optional<Action> findByCode(String code);

    List<Action> findAllByContexteAndActive(ContexteAction contexte, boolean active);

    boolean existsByCode(String code);
}
