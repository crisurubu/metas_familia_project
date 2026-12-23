package br.com.metas.familia.partnership.interfaces.dto;

import br.com.metas.familia.identity.application.port.dto.UsuarioPublicoDto;
import br.com.metas.familia.partnership.domain.enums.StatusConvite;

import java.time.Instant;
import java.util.UUID;

public record ConviteResponse(
        UUID id,
        String token,
        UsuarioPublicoDto remetente,
        String telefoneDestino,
        String emailDestino,
        UUID metaId,
        StatusConvite status,
        Instant expiraEm,
        Instant criadoEm
) {
}