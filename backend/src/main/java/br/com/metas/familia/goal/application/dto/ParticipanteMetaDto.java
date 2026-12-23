package br.com.metas.familia.goal.application.dto;

import br.com.metas.familia.goal.domain.model.ParticipanteMeta;
import br.com.metas.familia.goal.domain.model.enums.PapelParticipante;

import java.time.Instant;
import java.util.UUID;

public record ParticipanteMetaDto(
        UUID id,
        UUID usuarioId,
        String nome,
        PapelParticipante papel,
        Instant adicionadoEm
) {
    public static ParticipanteMetaDto de(ParticipanteMeta participante, String nome) {
        return new ParticipanteMetaDto(
                participante.getId(),
                participante.getUsuarioId(),
                nome,
                participante.getPapel(),
                participante.getAdicionadoEm()
        );
    }
}