package br.com.metas.familia.identity.infrastructure.persistence.adapter;

import br.com.metas.familia.identity.domain.model.Usuario;
import br.com.metas.familia.identity.domain.repository.UsuarioRepository;
import br.com.metas.familia.identity.domain.valueobject.Email;
import br.com.metas.familia.identity.domain.valueobject.Telefone;
import br.com.metas.familia.identity.domain.valueobject.Username;
import br.com.metas.familia.identity.infrastructure.persistence.entity.UsuarioEntity;
import br.com.metas.familia.identity.infrastructure.persistence.mapper.UsuarioMapper;
import br.com.metas.familia.identity.infrastructure.persistence.repository.UsuarioJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class UsuarioRepositoryAdapter implements UsuarioRepository {

    private final UsuarioJpaRepository jpaRepository;

    public UsuarioRepositoryAdapter(UsuarioJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        UsuarioEntity entity = UsuarioMapper.toEntity(usuario);
        UsuarioEntity salvo = jpaRepository.save(entity);
        return UsuarioMapper.toDomain(salvo);
    }

    @Override
    public Optional<Usuario> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(UsuarioMapper::toDomain);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(Email email) {
        return jpaRepository.findByEmail(email.valor()).map(UsuarioMapper::toDomain);
    }

    @Override
    public Optional<Usuario> buscarPorUsername(Username username) {
        return jpaRepository.findByUsername(username.valor()).map(UsuarioMapper::toDomain);
    }

    @Override
    public Optional<Usuario> buscarPorTelefone(Telefone telefone) {
        return jpaRepository.findByTelefone(telefone.getValor()).map(UsuarioMapper::toDomain);
    }

    @Override
    public List<Usuario> buscarPorTermo(String termo) {
        return jpaRepository.buscarPorTermo(termo)
                .stream()
                .map(UsuarioMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existePorEmail(Email email) {
        return jpaRepository.existsByEmail(email.valor());
    }

    @Override
    public boolean existePorUsername(Username username) {
        return jpaRepository.existsByUsername(username.valor());
    }

    @Override
    public boolean existePorTelefone(Telefone telefone) {
        return jpaRepository.existsByTelefone(telefone.getValor());
    }
}