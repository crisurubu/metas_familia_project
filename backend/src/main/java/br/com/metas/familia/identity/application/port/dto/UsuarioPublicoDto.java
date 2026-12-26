package br.com.metas.familia.identity.application.port.dto;

import java.util.UUID;

public record UsuarioPublicoDto(
        UUID id,
        String nome,
        String username,
        String email,
        String telefone
) {
}