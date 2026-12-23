package br.com.metas.familia.identity.domain.repository;

import br.com.metas.familia.identity.domain.model.Usuario;
import br.com.metas.familia.identity.domain.valueobject.Email;
import br.com.metas.familia.identity.domain.valueobject.Telefone;
import br.com.metas.familia.identity.domain.valueobject.Username;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository {
    Usuario salvar(Usuario usuario);
    Optional<Usuario> buscarPorId(UUID id);
    Optional<Usuario> buscarPorEmail(Email email);
    Optional<Usuario> buscarPorUsername(Username username);
    Optional<Usuario> buscarPorTelefone(Telefone telefone);
    List<Usuario> buscarPorTermo(String termo);
    boolean existePorEmail(Email email);
    boolean existePorUsername(Username username);
    boolean existePorTelefone(Telefone telefone);
}