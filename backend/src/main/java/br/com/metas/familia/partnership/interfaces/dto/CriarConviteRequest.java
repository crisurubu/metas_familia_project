package br.com.metas.familia.partnership.interfaces.dto;

import java.util.UUID;

public record CriarConviteRequest(
        String telefoneDestino,
        String emailDestino,
        UUID metaId
) {
}