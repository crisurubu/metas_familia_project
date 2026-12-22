package br.com.metas.familia.goal.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CriarMetaCommand(
        UUID donoId,
        String titulo,
        String chavePix,
        BigDecimal valorAlvo
) {
}