package br.com.metas.familia.goal.interfaces.dto;

import br.com.metas.familia.goal.domain.model.enums.FrequenciaMeta;
import br.com.metas.familia.goal.domain.model.enums.TipoMeta;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CriarMetaRequest(
        @NotBlank(message = "O título da meta é obrigatório.")
        @Size(max = 140, message = "O título deve ter no máximo 140 caracteres.")
        String titulo,

        @NotBlank(message = "A chave PIX é obrigatória.")
        @Size(max = 160, message = "A chave PIX deve ter no máximo 160 caracteres.")
        String chavePix,

        @NotNull(message = "O valor alvo é obrigatório.")
        @DecimalMin(value = "0.01", message = "O valor alvo deve ser maior que zero.")
        BigDecimal valorAlvo,

        TipoMeta tipoMeta,

        LocalDate dataAlvo,

        FrequenciaMeta frequencia,

        Boolean valorDivididoPorParticipante
) {
        public CriarMetaRequest {
                if (tipoMeta == null) {
                        tipoMeta = TipoMeta.PROGRESSIVA;
                }
                if (valorDivididoPorParticipante == null) {
                        valorDivididoPorParticipante = false;
                }
        }
}