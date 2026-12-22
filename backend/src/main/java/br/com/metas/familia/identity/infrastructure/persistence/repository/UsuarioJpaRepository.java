package br.com.metas.familia.identity.infrastructure.persistence.repository;

import br.com.metas.familia.identity.infrastructure.persistence.entity.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsuarioJpaRepository extends JpaRepository<UsuarioEntity, UUID> {

    Optional<UsuarioEntity> findByEmail(String email);

    Optional<UsuarioEntity> findByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    @Query("""
            SELECT u FROM UsuarioEntity u
            WHERE LOWER(u.nome) LIKE LOWER(CONCAT('%', :termo, '%'))
               OR LOWER(u.username) LIKE LOWER(CONCAT('%', :termo, '%'))
               OR LOWER(u.email) LIKE LOWER(CONCAT('%', :termo, '%'))
            """)
    List<UsuarioEntity> buscarPorTermo(@Param("termo") String termo);
}