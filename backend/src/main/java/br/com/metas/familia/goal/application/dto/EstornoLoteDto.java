package br.com.metas.familia.goal.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record EstornoLoteDto(
        UUID loteEstornoId,
        UUID parceiroId,
        String parceiroNome,
        BigDecimal valorTotalEstornado,
        int quantidadeParcelas,
        Instant ocorridoEm,
        List<ExtratoItemDto> itens
) {
}