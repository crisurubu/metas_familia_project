package br.com.metas.familia.identity.domain.model;

import br.com.metas.familia.identity.domain.enums.StatusUsuario;
import br.com.metas.familia.identity.domain.valueobject.Email;
import br.com.metas.familia.identity.domain.valueobject.Telefone;
import br.com.metas.familia.identity.domain.valueobject.Username;
import br.com.metas.familia.shared.domain.exception.DominioException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Usuario {

    private final UUID id;
    private String nome;
    private Username username;
    private Email email;
    private Telefone telefone;
    private String senhaHash;
    private StatusUsuario status;
    private final Instant criadoEm;

    public Usuario(
            UUID id,
            String nome,
            Username username,
            Email email,
            Telefone telefone,
            String senhaHash,
            StatusUsuario status,
            Instant criadoEm
    ) {
        this.id = Objects.requireNonNullElseGet(id, UUID::randomUUID);
        this.nome = requireNonBlank(nome, "Nome é obrigatório.");
        this.username = Objects.requireNonNull(username, "Username é obrigatório.");
        this.email = Objects.requireNonNull(email, "E-mail é obrigatório.");
        this.telefone = telefone; // mantém opcional no construtor só para carregar usuários antigos do banco
        this.senhaHash = requireNonBlank(senhaHash, "Senha hash é obrigatória.");
        this.status = Objects.requireNonNullElse(status, StatusUsuario.ATIVO);
        this.criadoEm = Objects.requireNonNullElseGet(criadoEm, Instant::now);
    }

    public static Usuario criarNovo(
            String nome,
            String username,
            String email,
            String telefone,
            String senhaHash
    ) {
        return new Usuario(
                UUID.randomUUID(),
                nome,
                new Username(username),
                new Email(email),
                new Telefone(telefone),
                senhaHash,
                StatusUsuario.ATIVO,
                Instant.now()
        );
    }

    public void atualizarTelefone(String novoTelefone) {
        this.telefone = new Telefone(novoTelefone);
    }

    public void ativar() {
        this.status = StatusUsuario.ATIVO;
    }

    public void inativar() {
        this.status = StatusUsuario.INATIVO;
    }

    public boolean estaAtivo() {
        return this.status == StatusUsuario.ATIVO;
    }

    private static String requireNonBlank(String valor, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new DominioException(mensagem);
        }
        return valor.trim();
    }

    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public Username getUsername() { return username; }
    public Email getEmail() { return email; }
    public Telefone getTelefone() { return telefone; }
    public String getSenhaHash() { return senhaHash; }
    public StatusUsuario getStatus() { return status; }
    public Instant getCriadoEm() { return criadoEm; }
}