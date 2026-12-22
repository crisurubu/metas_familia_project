package br.com.metas.familia.goal.infrastructure.persistence.repository;

import br.com.metas.familia.goal.infrastructure.persistence.entity.MetaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MetaJpaRepository extends JpaRepository<MetaEntity, UUID> {

    @Query("SELECT DISTINCT m FROM MetaEntity m LEFT JOIN m.participantes p WHERE m.id = :id AND (m.donoId = :usuarioId OR p.usuarioId = :usuarioId)")
    Optional<MetaEntity> findByIdEParticipante(@Param("id") UUID id, @Param("usuarioId") UUID usuarioId);

    @Query("SELECT DISTINCT m FROM MetaEntity m LEFT JOIN m.participantes p WHERE m.donoId = :usuarioId OR p.usuarioId = :usuarioId ORDER BY m.criadoEm DESC")
    List<MetaEntity> findAllByParticipanteOrderByCriadoEmDesc(@Param("usuarioId") UUID usuarioId);
}