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
import java.util.UUID;

public record MetaResumoDto(
        UUID id,
        String titulo,
        BigDecimal valorAlvo,
        String chavePix,
        UUID donoId,
        String donoNome,
        List<ParticipanteDto> participantes,
        BigDecimal valorAcumulado,
        BigDecimal percentualConcluido,
        int totalLinhas,
        long linhasConfirmadas,
        StatusMeta status,
        TipoMeta tipoMeta,
        LocalDate dataAlvo,
        FrequenciaMeta frequencia,
        boolean valorDivididoPorParticipante,
        Instant criadoEm
) {
    public record ParticipanteDto(UUID usuarioId, String nome) {}

    public static MetaResumoDto de(Meta meta, String donoNome, List<ParticipanteDto> participantes) {
        BigDecimal alvo = meta.getValorAlvo().valor();
        BigDecimal acumulado = meta.getValorAcumulado();
        BigDecimal percentual = alvo.compareTo(BigDecimal.ZERO) > 0
                ? acumulado.multiply(BigDecimal.valueOf(100)).divide(alvo, 2, RoundingMode.HALF_EVEN)
                : BigDecimal.ZERO;
        long confirmadas = meta.getLinhas().stream().filter(LinhaMeta::isConfirmada).count();

        return new MetaResumoDto(
                meta.getId(),
                meta.getTitulo(),
                alvo,
                meta.getChavePix(),
                meta.getDonoId(),
                donoNome,
                participantes,
                acumulado,
                percentual,
                meta.getLinhas().size(),
                confirmadas,
                meta.getStatus(),
                meta.getTipoMeta(),
                meta.getDataAlvo(),
                meta.getFrequencia(),
                meta.isValorDivididoPorParticipante(),
                meta.getCriadoEm()
        );
    }
}