package br.com.metas.familia.identity.domain.exception;

import br.com.metas.familia.shared.domain.exception.DominioException;

public class UsuarioJaExisteException extends DominioException {

    public UsuarioJaExisteException(String mensagem) {
        super(mensagem);
    }
}