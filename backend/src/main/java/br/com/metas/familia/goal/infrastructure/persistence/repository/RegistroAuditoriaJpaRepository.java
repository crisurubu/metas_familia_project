package br.com.metas.familia.goal.infrastructure.persistence.repository;

import br.com.metas.familia.goal.infrastructure.persistence.entity.RegistroAuditoriaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface RegistroAuditoriaJpaRepository extends JpaRepository<RegistroAuditoriaEntity, UUID> {
    List<RegistroAuditoriaEntity> findByMetaIdOrderByOcorridoEmDesc(UUID metaId);

    List<RegistroAuditoriaEntity> findByMetaIdAndOcorridoEmGreaterThanEqualAndOcorridoEmLessThanOrderByOcorridoEmDesc(
            UUID metaId,
            Instant inicio,
            Instant fim
    );
}