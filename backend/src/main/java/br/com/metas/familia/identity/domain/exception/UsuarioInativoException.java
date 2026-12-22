package br.com.metas.familia.identity.domain.exception;

import br.com.metas.familia.shared.domain.exception.DominioException;

public class UsuarioInativoException extends DominioException {

    public UsuarioInativoException(String mensagem) {
        super(mensagem);
    }
}