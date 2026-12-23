package br.com.metas.familia.goal.domain.model;

import br.com.metas.familia.goal.domain.model.enums.PapelParticipante;
import br.com.metas.familia.shared.domain.exception.DominioException;

import java.time.Instant;
import java.util.UUID;

public class ParticipanteMeta {

    private final UUID id;
    private final UUID metaId;
    private final UUID usuarioId;
    private final PapelParticipante papel;
    private final Instant adicionadoEm;

    public ParticipanteMeta(
            UUID id,
            UUID metaId,
            UUID usuarioId,
            PapelParticipante papel,
            Instant adicionadoEm
    ) {
        if (metaId == null) {
            throw new DominioException("A meta do participante é obrigatória.");
        }
        if (usuarioId == null) {
            throw new DominioException("O usuário participante é obrigatório.");
        }
        if (papel == null) {
            throw new DominioException("O papel do participante é obrigatório.");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.metaId = metaId;
        this.usuarioId = usuarioId;
        this.papel = papel;
        this.adicionadoEm = adicionadoEm != null ? adicionadoEm : Instant.now();
    }

    public static ParticipanteMeta criarDono(UUID metaId, UUID usuarioId) {
        return new ParticipanteMeta(UUID.randomUUID(), metaId, usuarioId, PapelParticipante.DONO, Instant.now());
    }

    public static ParticipanteMeta criarParceiro(UUID metaId, UUID usuarioId) {
        return new ParticipanteMeta(UUID.randomUUID(), metaId, usuarioId, PapelParticipante.PARCEIRO, Instant.now());
    }

    public UUID getId() {
        return id;
    }

    public UUID getMetaId() {
        return metaId;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public PapelParticipante getPapel() {
        return papel;
    }

    public Instant getAdicionadoEm() {
        return adicionadoEm;
    }
}