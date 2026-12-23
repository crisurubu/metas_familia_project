package br.com.metas.familia.identity.infrastructure.seed;

import br.com.metas.familia.identity.domain.model.Usuario;
import br.com.metas.familia.identity.domain.repository.UsuarioRepository;
import br.com.metas.familia.identity.domain.valueobject.Email;
import br.com.metas.familia.identity.domain.valueobject.Telefone;
import br.com.metas.familia.identity.domain.valueobject.Username;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "app.seed.master.enabled", havingValue = "true", matchIfMissing = true)
public class UsuarioMasterSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(UsuarioMasterSeeder.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String nome;
    private final String username;
    private final String email;
    private final String telefone;
    private final String senha;

    public UsuarioMasterSeeder(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.master.nome:Cristiano Master}") String nome,
            @Value("${app.seed.master.username:admin}") String username,
            @Value("${app.seed.master.email:admin@metas.local}") String email,
            @Value("${app.seed.master.telefone:15999999999}") String telefone,
            @Value("${app.seed.master.senha:}") String senha
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.nome = nome;
        this.username = username;
        this.email = email;
        this.telefone = telefone;
        this.senha = senha;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (senha == null || senha.isBlank()) {
            log.warn("evento=SEED_USUARIO_MASTER status=IGNORADO motivo=SENHA_NAO_CONFIGURADA");
            return;
        }

        Email emailVo = new Email(email);
        Username usernameVo = new Username(username);
        Telefone telefoneVo = new Telefone(telefone);

        if (usuarioRepository.existePorEmail(emailVo)
                || usuarioRepository.existePorUsername(usernameVo)
                || usuarioRepository.existePorTelefone(telefoneVo)) {
            log.info("evento=SEED_USUARIO_MASTER status=IGNORADO motivo=JA_EXISTE");
            return;
        }

        String senhaHash = passwordEncoder.encode(senha);
        Usuario master = Usuario.criarNovo(
                nome,
                usernameVo.valor(),
                emailVo.valor(),
                telefoneVo.getValor(),
                senhaHash
        );
        usuarioRepository.salvar(master);

        log.info("evento=SEED_USUARIO_MASTER status=CRIADO username={}", master.getUsername().valor());
    }
}