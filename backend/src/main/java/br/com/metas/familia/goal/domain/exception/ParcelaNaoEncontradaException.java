package br.com.metas.familia.goal.domain.exception;

import br.com.metas.familia.shared.domain.exception.DominioException;

public class ParcelaNaoEncontradaException extends DominioException {
    public ParcelaNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}