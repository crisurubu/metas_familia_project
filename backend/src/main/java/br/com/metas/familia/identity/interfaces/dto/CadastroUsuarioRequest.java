package br.com.metas.familia.identity.interfaces.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroUsuarioRequest(
        @NotBlank(message = "Nome é obrigatório.")
        @Size(min = 2, max = 120, message = "Nome deve ter entre 2 e 120 caracteres.")
        String nome,

        @NotBlank(message = "Username é obrigatório.")
        @Size(min = 3, max = 60, message = "Username deve ter entre 3 e 60 caracteres.")
        String username,

        @NotBlank(message = "E-mail é obrigatório.")
        @Email(message = "E-mail inválido.")
        String email,

        @NotBlank(message = "Telefone é obrigatório.")
        @Size(min = 10, max = 20, message = "Informe um telefone válido com DDD.")
        String telefone,

        @NotBlank(message = "Senha é obrigatória.")
        @Size(min = 6, max = 100, message = "Senha deve ter no mínimo 6 caracteres.")
        String senha
) {
}