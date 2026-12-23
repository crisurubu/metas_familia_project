package br.com.metas.familia.partnership.interfaces.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SolicitarParceriaRequest(
        @NotNull(message = "Informe o ID do usuário destinatário.")
        UUID destinatarioId
) {
}