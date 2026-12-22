package br.com.metas.familia.goal.interfaces.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CriarMetaRequest(
        @NotBlank(message = "O título da meta é obrigatório.")
        @Size(max = 140, message = "O título deve ter no máximo 140 caracteres.")
        String titulo,

        @NotBlank(message = "A chave PIX é obrigatória.")
        @Size(max = 160, message = "A chave PIX deve ter no máximo 160 caracteres.")
        String chavePix,

        @NotNull(message = "O valor alvo é obrigatório.")
        @DecimalMin(value = "0.01", message = "O valor alvo deve ser maior que zero.")
        BigDecimal valorAlvo
) {
}