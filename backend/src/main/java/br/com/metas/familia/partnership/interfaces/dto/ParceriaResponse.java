package br.com.metas.familia.partnership.interfaces.dto;

import br.com.metas.familia.identity.application.port.dto.UsuarioPublicoDto;
import br.com.metas.familia.partnership.domain.enums.StatusParceria;

import java.time.Instant;
import java.util.UUID;

public record ParceriaResponse(
        UUID id,
        UsuarioPublicoDto parceiro,
        StatusParceria status,
        boolean enviadaPorMim,
        Instant criadoEm,
        Instant atualizadoEm
) {
}