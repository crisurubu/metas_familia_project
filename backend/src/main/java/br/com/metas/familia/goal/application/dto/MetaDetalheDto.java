package br.com.metas.familia.goal.application.dto;

import br.com.metas.familia.goal.domain.model.LinhaMeta;
import br.com.metas.familia.goal.domain.model.Meta;
import br.com.metas.familia.goal.domain.model.enums.FrequenciaMeta;
import br.com.metas.familia.goal.domain.model.enums.StatusMeta;
import br.com.metas.familia.goal.domain.model.enums.TipoMeta;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public record MetaDetalheDto(
        UUID id,
        String titulo,
        BigDecimal valorAlvo,
        String chavePix,
        UUID donoId,
        String donoNome,
        BigDecimal valorAcumulado,
        BigDecimal percentualConcluido,
        int totalLinhas,
        long linhasConfirmadas,
        StatusMeta status,
        TipoMeta tipoMeta,
        LocalDate dataAlvo,
        FrequenciaMeta frequencia,
        boolean valorDivididoPorParticipante,
        Instant criadoEm,
        List<ParticipanteMetaDto> participantes,
        List<LinhaMetaDto> linhas
) {
    public static MetaDetalheDto de(
            Meta meta,
            String donoNome,
            List<ParticipanteMetaDto> participantesDto
    ) {
        BigDecimal alvo = meta.getValorAlvo().valor();
        BigDecimal acumulado = meta.getValorAcumulado();
        BigDecimal percentual = alvo.compareTo(BigDecimal.ZERO) > 0
                ? acumulado.multiply(BigDecimal.valueOf(100)).divide(alvo, 2, RoundingMode.HALF_EVEN)
                : BigDecimal.ZERO;

        long confirmadas = meta.getLinhas().stream()
                .filter(LinhaMeta::isConfirmada)
                .count();

        Map<UUID, String> nomesPorId = participantesDto.stream()
                .collect(Collectors.toMap(
                        ParticipanteMetaDto::usuarioId,
                        ParticipanteMetaDto::nome,
                        (existente, novo) -> existente
                ));

        List<LinhaMetaDto> linhasDto = meta.getLinhas().stream()
                .map(linha -> LinhaMetaDto.de(linha, nomesPorId.get(linha.getConfirmadaPor())))
                .toList();

        return new MetaDetalheDto(
                meta.getId(),
                meta.getTitulo(),
                alvo,
                meta.getChavePix(),
                meta.getDonoId(),
                donoNome,
                acumulado,
                percentual,
                linhasDto.size(),
                confirmadas,
                meta.getStatus(),
                meta.getTipoMeta(),
                meta.getDataAlvo(),
                meta.getFrequencia(),
                meta.isValorDivididoPorParticipante(),
                meta.getCriadoEm(),
                participantesDto,
                linhasDto
        );
    }
}