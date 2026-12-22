package br.com.metas.familia.identity.domain.valueobject;

import br.com.metas.familia.shared.domain.exception.DominioException;

public record Username(String valor) {

    public Username {
        if (valor == null || valor.isBlank()) {
            throw new DominioException("Username é obrigatório.");
        }
        valor = valor.trim().toLowerCase();
        if (valor.length() < 3) {
            throw new DominioException("Username deve ter ao menos 3 caracteres.");
        }
    }
}