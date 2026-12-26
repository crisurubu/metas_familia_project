package br.com.metas.familia.goal.application.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ExtratoMensalDto(
        UUID metaId,
        String metaTitulo,
        int ano,
        int mes,
        BigDecimal totalConfirmado,
        BigDecimal totalDesfeito,
        BigDecimal saldoLiquido,
        int quantidadeConfirmados,
        int quantidadeDesfeitos,
        List<ExtratoItemDto> itens,
        List<EstornoLoteDto> estornosAgrupados
) {
    public ExtratoMensalDto {
        itens = itens != null ? itens : List.of();
        estornosAgrupados = estornosAgrupados != null ? estornosAgrupados : List.of();
    }
}