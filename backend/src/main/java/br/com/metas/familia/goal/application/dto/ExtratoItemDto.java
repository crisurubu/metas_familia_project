package br.com.metas.familia.goal.application.dto;

import br.com.metas.familia.goal.domain.model.enums.AcaoAuditoria;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ExtratoItemDto(
        UUID id,
        int linhaNumero,
        BigDecimal valor,
        UUID usuarioId,
        String usuarioNome,
        AcaoAuditoria acao,
        Instant ocorridoEm,
        UUID loteEstornoId
) {
    // Construtor legado (mantém compatibilidade com chamadas existentes)
    public ExtratoItemDto(
            UUID id,
            int linhaNumero,
            BigDecimal valor,
            UUID usuarioId,
            String usuarioNome,
            AcaoAuditoria acao,
            Instant ocorridoEm
    ) {
        this(id, linhaNumero, valor, usuarioId, usuarioNome, acao, ocorridoEm, null);
    }
}