package br.com.metas.familia.partnership.infrastructure.persistence.repository;

import br.com.metas.familia.partnership.infrastructure.persistence.entity.ConviteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConviteJpaRepository extends JpaRepository<ConviteEntity, UUID> {

    Optional<ConviteEntity> findByToken(String token);

    List<ConviteEntity> findByRemetenteIdOrderByCriadoEmDesc(UUID remetenteId);
}