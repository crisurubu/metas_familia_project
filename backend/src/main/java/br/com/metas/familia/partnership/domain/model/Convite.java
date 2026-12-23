package br.com.metas.familia.partnership.domain.model;

import br.com.metas.familia.partnership.domain.enums.StatusConvite;
import br.com.metas.familia.partnership.domain.exception.ConviteInvalidoException;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public class Convite {

    private static final Duration VALIDADE_PADRAO = Duration.ofDays(7);

    private final UUID id;
    private final String token;
    private final UUID remetenteId;
    private final String telefoneDestino;
    private final String emailDestino;
    private final UUID metaId;
    private StatusConvite status;
    private final Instant expiraEm;
    private final Instant criadoEm;

    private Convite(
            UUID id,
            String token,
            UUID remetenteId,
            String telefoneDestino,
            String emailDestino,
            UUID metaId,
            StatusConvite status,
            Instant expiraEm,
            Instant criadoEm
    ) {
        this.id = id;
        this.token = token;
        this.remetenteId = remetenteId;
        this.telefoneDestino = telefoneDestino;
        this.emailDestino = emailDestino;
        this.metaId = metaId;
        this.status = status;
        this.expiraEm = expiraEm;
        this.criadoEm = criadoEm;
    }

    public static Convite criarNovo(
            UUID remetenteId,
            String telefoneDestino,
            String emailDestino,
            UUID metaId
    ) {
        if (remetenteId == null) {
            throw new ConviteInvalidoException("Remetente do convite é obrigatório.");
        }
        boolean semTelefone = telefoneDestino == null || telefoneDestino.isBlank();
        boolean semEmail = emailDestino == null || emailDestino.isBlank();
        if (semTelefone && semEmail) {
            throw new ConviteInvalidoException("Informe ao menos um telefone ou e-mail de destino.");
        }

        Instant agora = Instant.now();
        String token = UUID.randomUUID().toString().replace("-", "");

        return new Convite(
                UUID.randomUUID(),
                token,
                remetenteId,
                semTelefone ? null : telefoneDestino.trim(),
                semEmail ? null : emailDestino.trim().toLowerCase(),
                metaId,
                StatusConvite.PENDENTE,
                agora.plus(VALIDADE_PADRAO),
                agora
        );
    }

    public static Convite restaurar(
            UUID id,
            String token,
            UUID remetenteId,
            String telefoneDestino,
            String emailDestino,
            UUID metaId,
            StatusConvite status,
            Instant expiraEm,
            Instant criadoEm
    ) {
        return new Convite(
                id,
                token,
                remetenteId,
                telefoneDestino,
                emailDestino,
                metaId,
                status,
                expiraEm,
                criadoEm
        );
    }

    public boolean estaExpirado() {
        return Instant.now().isAfter(this.expiraEm);
    }

    public void aceitar(UUID usuarioQueAceitouId) {
        if (this.remetenteId.equals(usuarioQueAceitouId)) {
            throw new ConviteInvalidoException("Você não pode aceitar o próprio convite.");
        }
        if (this.status != StatusConvite.PENDENTE) {
            throw new ConviteInvalidoException("Este convite já foi utilizado ou cancelado.");
        }
        if (estaExpirado()) {
            this.status = StatusConvite.EXPIRADO;
            throw new ConviteInvalidoException("Este convite expirou.");
        }
        this.status = StatusConvite.ACEITO;
    }

    public void recusar(UUID usuarioQueRecusouId) {
        if (this.remetenteId.equals(usuarioQueRecusouId)) {
            throw new ConviteInvalidoException("Você não pode recusar o próprio convite.");
        }
        if (this.status != StatusConvite.PENDENTE) {
            throw new ConviteInvalidoException("Este convite já foi utilizado ou cancelado.");
        }
        if (estaExpirado()) {
            this.status = StatusConvite.EXPIRADO;
            throw new ConviteInvalidoException("Este convite expirou.");
        }
        this.status = StatusConvite.RECUSADO;
    }

    public UUID getId() {
        return id;
    }

    public String getToken() {
        return token;
    }

    public UUID getRemetenteId() {
        return remetenteId;
    }

    public String getTelefoneDestino() {
        return telefoneDestino;
    }

    public String getEmailDestino() {
        return emailDestino;
    }

    public UUID getMetaId() {
        return metaId;
    }

    public StatusConvite getStatus() {
        return status;
    }

    public Instant getExpiraEm() {
        return expiraEm;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}