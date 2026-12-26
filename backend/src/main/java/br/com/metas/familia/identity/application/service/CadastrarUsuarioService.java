package br.com.metas.familia.identity.application.service;

import br.com.metas.familia.identity.application.port.dto.UsuarioPublicoDto;
import br.com.metas.familia.identity.domain.exception.UsuarioJaExisteException;
import br.com.metas.familia.identity.domain.model.Usuario;
import br.com.metas.familia.identity.domain.repository.UsuarioRepository;
import br.com.metas.familia.identity.domain.valueobject.Email;
import br.com.metas.familia.identity.domain.valueobject.Telefone;
import br.com.metas.familia.identity.domain.valueobject.Username;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CadastrarUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public CadastrarUsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioPublicoDto executar(
            String nome,
            String username,
            String email,
            String telefone,
            String senhaPura
    ) {
        Email emailVo = new Email(email);
        Username usernameVo = new Username(username);
        Telefone telefoneVo = new Telefone(telefone);

        if (usuarioRepository.existePorEmail(emailVo)) {
            throw new UsuarioJaExisteException("Já existe um usuário cadastrado com este e-mail.");
        }
        if (usuarioRepository.existePorUsername(usernameVo)) {
            throw new UsuarioJaExisteException("Já existe um usuário cadastrado com este username.");
        }
        if (usuarioRepository.existePorTelefone(telefoneVo)) {
            throw new UsuarioJaExisteException("Já existe um usuário cadastrado com este telefone.");
        }

        String senhaHash = passwordEncoder.encode(senhaPura);
        Usuario novoUsuario = Usuario.criarNovo(
                nome,
                usernameVo.valor(),
                emailVo.valor(),
                telefoneVo.getValor(),
                senhaHash
        );
        Usuario salvo = usuarioRepository.salvar(novoUsuario);

        return new UsuarioPublicoDto(
                salvo.getId(),
                salvo.getNome(),
                salvo.getUsername().valor(),
                salvo.getEmail().valor(),
                salvo.getTelefone() != null ? salvo.getTelefone().getValor() : null
        );
    }
}