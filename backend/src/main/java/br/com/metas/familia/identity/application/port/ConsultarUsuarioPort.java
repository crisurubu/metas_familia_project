package br.com.metas.familia.identity.application.port;

import br.com.metas.familia.identity.application.port.dto.UsuarioPublicoDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConsultarUsuarioPort {
    Optional<UsuarioPublicoDto> buscarPorId(UUID id);
    Optional<UsuarioPublicoDto> buscarPorUsernameOuEmail(String identificador);
    List<UsuarioPublicoDto> buscarPorTermo(String termo);
}