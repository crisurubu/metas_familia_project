package br.com.metas.familia.partnership.infrastructure.persistence.repository;

import br.com.metas.familia.partnership.domain.enums.StatusConvite;
import br.com.metas.familia.partnership.infrastructure.persistence.entity.ConviteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConviteJpaRepository extends JpaRepository<ConviteEntity, UUID> {

    Optional<ConviteEntity> findByToken(String token);

    List<ConviteEntity> findByRemetenteIdOrderByCriadoEmDesc(UUID remetenteId);

    @Query("""
        SELECT c FROM ConviteEntity c
        WHERE c.status = :status
          AND (
            (:email IS NOT NULL AND LOWER(c.emailDestino) = LOWER(:email))
            OR (:telefone IS NOT NULL AND c.telefoneDestino LIKE CONCAT('%', :telefone))
          )
        ORDER BY c.criadoEm DESC
    """)
    List<ConviteEntity> findRecebidosPorStatus(
            @Param("status") StatusConvite status,
            @Param("email") String email,
            @Param("telefone") String telefone
    );
}