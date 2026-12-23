package br.com.metas.familia.partnership.domain.model;

import br.com.metas.familia.partnership.domain.enums.StatusParceria;
import br.com.metas.familia.partnership.domain.exception.ParceriaInvalidaException;

import java.time.Instant;
import java.util.UUID;

public class Parceria {

    private final UUID id;
    private UUID solicitanteId;
    private UUID destinatarioId;
    private StatusParceria status;
    private final Instant criadoEm;
    private Instant atualizadoEm;

    private Parceria(
            UUID id,
            UUID solicitanteId,
            UUID destinatarioId,
            StatusParceria status,
            Instant criadoEm,
            Instant atualizadoEm
    ) {
        this.id = id;
        this.solicitanteId = solicitanteId;
        this.destinatarioId = destinatarioId;
        this.status = status;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    public static Parceria criarNova(UUID solicitanteId, UUID destinatarioId) {
        if (solicitanteId == null || destinatarioId == null) {
            throw new ParceriaInvalidaException("Solicitante e destinatário são obrigatórios.");
        }
        if (solicitanteId.equals(destinatarioId)) {
            throw new ParceriaInvalidaException("Você não pode enviar uma solicitação de parceria para si mesmo.");
        }
        Instant agora = Instant.now();
        return new Parceria(
                UUID.randomUUID(),
                solicitanteId,
                destinatarioId,
                StatusParceria.PENDENTE,
                agora,
                agora
        );
    }

    public static Parceria criarJaAceita(UUID solicitanteId, UUID destinatarioId) {
        if (solicitanteId == null || destinatarioId == null) {
            throw new ParceriaInvalidaException("Solicitante e destinatário são obrigatórios.");
        }
        if (solicitanteId.equals(destinatarioId)) {
            throw new ParceriaInvalidaException("Você não pode ser parceiro de si mesmo.");
        }
        Instant agora = Instant.now();
        return new Parceria(
                UUID.randomUUID(),
                solicitanteId,
                destinatarioId,
                StatusParceria.ACEITA,
                agora,
                agora
        );
    }

    public static Parceria restaurar(
            UUID id,
            UUID solicitanteId,
            UUID destinatarioId,
            StatusParceria status,
            Instant criadoEm,
            Instant atualizadoEm
    ) {
        return new Parceria(id, solicitanteId, destinatarioId, status, criadoEm, atualizadoEm);
    }

    public void aceitar(UUID usuarioAutenticadoId) {
        if (!this.destinatarioId.equals(usuarioAutenticadoId)) {
            throw new ParceriaInvalidaException("Apenas o destinatário pode aceitar esta solicitação.");
        }
        if (this.status != StatusParceria.PENDENTE) {
            throw new ParceriaInvalidaException("Esta solicitação não está mais pendente.");
        }
        this.status = StatusParceria.ACEITA;
        this.atualizadoEm = Instant.now();
    }

    public void recusar(UUID usuarioAutenticadoId) {
        if (!this.destinatarioId.equals(usuarioAutenticadoId)) {
            throw new ParceriaInvalidaException("Apenas o destinatário pode recusar esta solicitação.");
        }
        if (this.status != StatusParceria.PENDENTE) {
            throw new ParceriaInvalidaException("Esta solicitação não está mais pendente.");
        }
        this.status = StatusParceria.RECUSADA;
        this.atualizadoEm = Instant.now();
    }

    public void reenviar(UUID novoSolicitanteId, UUID novoDestinatarioId) {
        if (this.status != StatusParceria.RECUSADA) {
            throw new ParceriaInvalidaException("Apenas solicitações recusadas podem ser reenviadas.");
        }
        if (novoSolicitanteId == null || novoDestinatarioId == null) {
            throw new ParceriaInvalidaException("Solicitante e destinatário são obrigatórios.");
        }
        if (novoSolicitanteId.equals(novoDestinatarioId)) {
            throw new ParceriaInvalidaException("Você não pode enviar uma solicitação de parceria para si mesmo.");
        }
        this.solicitanteId = novoSolicitanteId;
        this.destinatarioId = novoDestinatarioId;
        this.status = StatusParceria.PENDENTE;
        this.atualizadoEm = Instant.now();
    }

    public void forcarAceiteViaConvite() {
        this.status = StatusParceria.ACEITA;
        this.atualizadoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getSolicitanteId() {
        return solicitanteId;
    }

    public UUID getDestinatarioId() {
        return destinatarioId;
    }

    public StatusParceria getStatus() {
        return status;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }
}