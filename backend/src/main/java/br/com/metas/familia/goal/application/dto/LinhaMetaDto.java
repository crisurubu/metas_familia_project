package br.com.metas.familia.goal.application.dto;

import br.com.metas.familia.goal.domain.model.LinhaMeta;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record LinhaMetaDto(
        UUID id,
        int numero,
        BigDecimal valorDeposito,
        BigDecimal valorAcumuladoTeorico,
        boolean confirmada,
        UUID confirmadaPor,
        Instant confirmadaEm
) {
    public static LinhaMetaDto de(LinhaMeta linha) {
        return new LinhaMetaDto(
                linha.getId(),
                linha.getNumero(),
                linha.getValorDeposito().valor(),
                linha.getValorAcumuladoTeorico().valor(),
                linha.isConfirmada(),
                linha.getConfirmadaPor(),
                linha.getConfirmadaEm()
        );
    }
}