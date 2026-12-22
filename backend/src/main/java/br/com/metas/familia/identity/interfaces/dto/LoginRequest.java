package br.com.metas.familia.identity.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "E-mail ou username é obrigatório.")
        String identificador,

        @NotBlank(message = "Senha é obrigatória.")
        String senha
) {
}