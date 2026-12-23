package br.com.metas.familia.identity.infrastructure.persistence.mapper;

import br.com.metas.familia.identity.domain.model.Usuario;
import br.com.metas.familia.identity.domain.valueobject.Email;
import br.com.metas.familia.identity.domain.valueobject.Telefone;
import br.com.metas.familia.identity.domain.valueobject.Username;
import br.com.metas.familia.identity.infrastructure.persistence.entity.UsuarioEntity;

public final class UsuarioMapper {

    private UsuarioMapper() {
    }

    public static UsuarioEntity toEntity(Usuario usuario) {
        String telefone = usuario.getTelefone() != null
                ? usuario.getTelefone().getValor()
                : null;

        return new UsuarioEntity(
                usuario.getId(),
                usuario.getNome(),
                usuario.getUsername().valor(),
                usuario.getEmail().valor(),
                telefone,
                usuario.getSenhaHash(),
                usuario.getStatus(),
                usuario.getCriadoEm()
        );
    }

    public static Usuario toDomain(UsuarioEntity entity) {
        Telefone telefone = (entity.getTelefone() != null && !entity.getTelefone().isBlank())
                ? new Telefone(entity.getTelefone())
                : null;

        return new Usuario(
                entity.getId(),
                entity.getNome(),
                new Username(entity.getUsername()),
                new Email(entity.getEmail()),
                telefone,
                entity.getSenhaHash(),
                entity.getStatus(),
                entity.getCriadoEm()
        );
    }
}