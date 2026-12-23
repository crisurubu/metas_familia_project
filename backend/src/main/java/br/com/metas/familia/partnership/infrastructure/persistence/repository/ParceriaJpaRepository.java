package br.com.metas.familia.partnership.infrastructure.persistence.repository;

import br.com.metas.familia.partnership.domain.enums.StatusParceria;
import br.com.metas.familia.partnership.infrastructure.persistence.entity.ParceriaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ParceriaJpaRepository extends JpaRepository<ParceriaEntity, UUID> {

    @Query("""
            SELECT p FROM ParceriaEntity p
            WHERE (p.solicitanteId = :usuarioA AND p.destinatarioId = :usuarioB)
               OR (p.solicitanteId = :usuarioB AND p.destinatarioId = :usuarioA)
            """)
    Optional<ParceriaEntity> buscarEntreUsuarios(
            @Param("usuarioA") UUID usuarioA,
            @Param("usuarioB") UUID usuarioB
    );

    @Query("""
            SELECT p FROM ParceriaEntity p
            WHERE (p.solicitanteId = :usuarioId OR p.destinatarioId = :usuarioId)
              AND p.status = :status
            ORDER BY p.atualizadoEm DESC
            """)
    List<ParceriaEntity> listarPorUsuarioEStatus(
            @Param("usuarioId") UUID usuarioId,
            @Param("status") StatusParceria status
    );

    List<ParceriaEntity> findByDestinatarioIdAndStatusOrderByCriadoEmDesc(
            UUID destinatarioId,
            StatusParceria status
    );
}