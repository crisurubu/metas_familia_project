package br.com.metas.familia.goal.application.dto;

import br.com.metas.familia.goal.domain.model.enums.FrequenciaMeta;
import br.com.metas.familia.goal.domain.model.enums.TipoMeta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CriarMetaCommand(
        UUID donoId,
        String titulo,
        String chavePix,
        BigDecimal valorAlvo,
        TipoMeta tipoMeta,
        LocalDate dataAlvo,
        FrequenciaMeta frequencia,
        boolean valorDivididoPorParticipante
) {
    // Construtor legado (mantém compatibilidade)
    public CriarMetaCommand(
            UUID donoId,
            String titulo,
            String chavePix,
            BigDecimal valorAlvo
    ) {
        this(donoId, titulo, chavePix, valorAlvo, TipoMeta.PROGRESSIVA, null, null, false);
    }
}