package br.com.metas.familia.identity.application.service;

import br.com.metas.familia.identity.application.port.dto.UsuarioPublicoDto;
import br.com.metas.familia.shared.domain.exception.DominioException;
import br.com.metas.familia.identity.domain.exception.UsuarioInativoException;
import br.com.metas.familia.identity.domain.model.Usuario;
import br.com.metas.familia.identity.domain.repository.UsuarioRepository;
import br.com.metas.familia.identity.domain.valueobject.Email;
import br.com.metas.familia.identity.domain.valueobject.Username;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AutenticarUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AutenticarUsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public UsuarioPublicoDto executar(String identificador, String senhaPura) {
        if (identificador == null || identificador.isBlank() || senhaPura == null || senhaPura.isBlank()) {
            throw new DominioException("Credenciais inválidas.");
        }

        Usuario usuario = buscarPorIdentificador(identificador)
                .orElseThrow(() -> new DominioException("Credenciais inválidas."));

        if (!passwordEncoder.matches(senhaPura, usuario.getSenhaHash())) {
            throw new DominioException("Credenciais inválidas.");
        }

        if (!usuario.estaAtivo()) {
            throw new UsuarioInativoException("Usuário inativo. Contate o administrador.");
        }

        return new UsuarioPublicoDto(
                usuario.getId(),
                usuario.getNome(),
                usuario.getUsername().valor(),
                usuario.getEmail().valor(),
                usuario.getTelefone() != null ? usuario.getTelefone().getValor() : null
        );
    }

    private Optional<Usuario> buscarPorIdentificador(String identificador) {
        String limpo = identificador.trim();
        if (limpo.contains("@")) {
            return usuarioRepository.buscarPorEmail(new Email(limpo));
        }
        return usuarioRepository.buscarPorUsername(new Username(limpo));
    }
}