package br.com.metas.familia.identity.infrastructure.persistence.mapper;

import br.com.metas.familia.identity.domain.model.Usuario;
import br.com.metas.familia.identity.domain.valueobject.Email;
import br.com.metas.familia.identity.domain.valueobject.Username;
import br.com.metas.familia.identity.infrastructure.persistence.entity.UsuarioEntity;

public final class UsuarioMapper {

    private UsuarioMapper() {
    }

    public static UsuarioEntity toEntity(Usuario usuario) {
        return new UsuarioEntity(
                usuario.getId(),
                usuario.getNome(),
                usuario.getUsername().valor(),
                usuario.getEmail().valor(),
                usuario.getSenhaHash(),
                usuario.getStatus(),
                usuario.getCriadoEm()
        );
    }

    public static Usuario toDomain(UsuarioEntity entity) {
        return new Usuario(
                entity.getId(),
                entity.getNome(),
                new Username(entity.getUsername()),
                new Email(entity.getEmail()),
                entity.getSenhaHash(),
                entity.getStatus(),
                entity.getCriadoEm()
        );
    }
}