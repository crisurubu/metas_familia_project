package br.com.metas.familia.goal.domain.exception;

import br.com.metas.familia.shared.domain.exception.DominioException;

public class MetaNaoEncontradaException extends DominioException {
    public MetaNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}