package br.com.metas.familia.identity.application.service;

import br.com.metas.familia.identity.application.port.ConsultarUsuarioPort;
import br.com.metas.familia.identity.application.port.dto.UsuarioPublicoDto;
import br.com.metas.familia.identity.domain.model.Usuario;
import br.com.metas.familia.identity.domain.repository.UsuarioRepository;
import br.com.metas.familia.identity.domain.valueobject.Email;
import br.com.metas.familia.identity.domain.valueobject.Username;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ConsultarUsuarioService implements ConsultarUsuarioPort {

    private final UsuarioRepository usuarioRepository;

    public ConsultarUsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UsuarioPublicoDto> buscarPorId(UUID id) {
        if (id == null) {
            return Optional.empty();
        }
        return usuarioRepository.buscarPorId(id)
                .filter(Usuario::estaAtivo)
                .map(this::toPublicoDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UsuarioPublicoDto> buscarPorUsernameOuEmail(String identificador) {
        if (identificador == null || identificador.isBlank()) {
            return Optional.empty();
        }
        String limpo = identificador.trim();
        Optional<Usuario> usuario = limpo.contains("@")
                ? usuarioRepository.buscarPorEmail(new Email(limpo))
                : usuarioRepository.buscarPorUsername(new Username(limpo));

        return usuario
                .filter(Usuario::estaAtivo)
                .map(this::toPublicoDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioPublicoDto> buscarPorTermo(String termo) {
        if (termo == null || termo.isBlank()) {
            return List.of();
        }
        return usuarioRepository.buscarPorTermo(termo.trim().toLowerCase())
                .stream()
                .filter(Usuario::estaAtivo)
                .map(this::toPublicoDto)
                .toList();
    }

    private UsuarioPublicoDto toPublicoDto(Usuario usuario) {
        return new UsuarioPublicoDto(
                usuario.getId(),
                usuario.getNome(),
                usuario.getUsername().valor(),
                usuario.getEmail().valor(),
                usuario.getTelefone() != null ? usuario.getTelefone().getValor() : null
        );
    }
}