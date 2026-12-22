package br.com.metas.familia.goal.application.dto;

import br.com.metas.familia.goal.domain.model.LinhaMeta;
import br.com.metas.familia.goal.domain.model.Meta;
import br.com.metas.familia.goal.domain.model.StatusMeta;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record MetaDetalheDto(
        UUID id,
        String titulo,
        BigDecimal valorAlvo,
        String chavePix,
        UUID donoId,
        BigDecimal valorAcumulado,
        BigDecimal percentualConcluido,
        int totalLinhas,
        long linhasConfirmadas,
        StatusMeta status,
        Instant criadoEm,
        List<ParticipanteMetaDto> participantes,
        List<LinhaMetaDto> linhas
) {
    public static MetaDetalheDto de(Meta meta) {
        BigDecimal alvo = meta.getValorAlvo().valor();
        BigDecimal acumulado = meta.getValorAcumulado();
        BigDecimal percentual = alvo.compareTo(BigDecimal.ZERO) > 0
                ? acumulado.multiply(BigDecimal.valueOf(100)).divide(alvo, 2, RoundingMode.HALF_EVEN)
                : BigDecimal.ZERO;
        long confirmadas = meta.getLinhas().stream().filter(LinhaMeta::isConfirmada).count();

        List<ParticipanteMetaDto> participantesDto = meta.getParticipantes().stream()
                .map(ParticipanteMetaDto::de)
                .toList();

        List<LinhaMetaDto> linhasDto = meta.getLinhas().stream()
                .map(LinhaMetaDto::de)
                .toList();

        return new MetaDetalheDto(
                meta.getId(),
                meta.getTitulo(),
                alvo,
                meta.getChavePix(),
                meta.getDonoId(),
                acumulado,
                percentual,
                linhasDto.size(),
                confirmadas,
                meta.getStatus(),
                meta.getCriadoEm(),
                participantesDto,
                linhasDto
        );
    }
}