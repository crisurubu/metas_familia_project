package br.com.metas.familia.goal.application.dto;

import br.com.metas.familia.goal.domain.model.PapelParticipante;
import br.com.metas.familia.goal.domain.model.ParticipanteMeta;

import java.time.Instant;
import java.util.UUID;

public record ParticipanteMetaDto(
        UUID id,
        UUID usuarioId,
        PapelParticipante papel,
        Instant adicionadoEm
) {
    public static ParticipanteMetaDto de(ParticipanteMeta participante) {
        return new ParticipanteMetaDto(
                participante.getId(),
                participante.getUsuarioId(),
                participante.getPapel(),
                participante.getAdicionadoEm()
        );
    }
}