package br.com.metas.familia.goal.domain.exception;

import br.com.metas.familia.shared.domain.exception.DominioException;

public class MetaInativaException extends DominioException {
    public MetaInativaException(String mensagem) {
        super(mensagem);
    }
}