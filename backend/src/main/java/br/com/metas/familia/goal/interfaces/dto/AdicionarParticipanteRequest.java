package br.com.metas.familia.goal.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

public record AdicionarParticipanteRequest(
        @NotBlank(message = "Informe o username ou e-mail do participante.")
        String identificador
) {}