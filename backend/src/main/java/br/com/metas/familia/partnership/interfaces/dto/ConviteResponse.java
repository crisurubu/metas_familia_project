package br.com.metas.familia.partnership.interfaces.dto;

import br.com.metas.familia.identity.application.port.dto.UsuarioPublicoDto;
import br.com.metas.familia.partnership.domain.enums.StatusConvite;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ConviteResponse(
        UUID id,
        String token,
        UsuarioPublicoDto remetente,
        String telefoneDestino,
        String emailDestino,
        UUID metaId,
        String metaTitulo,
        BigDecimal metaValorAlvo,
        StatusConvite status,
        Instant expiraEm,
        Instant criadoEm
) {
}