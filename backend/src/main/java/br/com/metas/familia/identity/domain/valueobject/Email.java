package br.com.metas.familia.identity.domain.valueobject;

import br.com.metas.familia.shared.domain.exception.DominioException;

import java.util.regex.Pattern;

public record Email(String valor) {

    private static final Pattern REGEX = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public Email {
        if (valor == null || valor.isBlank()) {
            throw new DominioException("E-mail é obrigatório.");
        }
        valor = valor.trim().toLowerCase();
        if (!REGEX.matcher(valor).matches()) {
            throw new DominioException("E-mail inválido.");
        }
    }
}