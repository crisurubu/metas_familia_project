package br.com.metas.familia.goal.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RemocaoParticipanteResultDto(
        MetaDetalheDto meta,
        boolean depositosEstornados,
        UUID participanteRemovidoId,
        String participanteRemovidoNome,
        BigDecimal totalEstornado,
        int quantidadeEstornos,
        Instant estornadoEm,
        List<ItemEstornoDto> itensEstornados
) {
    public record ItemEstornoDto(
            int linhaNumero,
            BigDecimal valor
    ) {}
}