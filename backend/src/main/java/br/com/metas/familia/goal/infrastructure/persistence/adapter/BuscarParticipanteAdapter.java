package br.com.metas.familia.goal.infrastructure.persistence.adapter;

import br.com.metas.familia.goal.application.port.BuscarParticipantePort;
import br.com.metas.familia.identity.application.port.ConsultarUsuarioPort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class BuscarParticipanteAdapter implements BuscarParticipantePort {

    private final ConsultarUsuarioPort consultarUsuarioPort;

    public BuscarParticipanteAdapter(ConsultarUsuarioPort consultarUsuarioPort) {
        this.consultarUsuarioPort = consultarUsuarioPort;
    }

    @Override
    public Optional<UUID> buscarIdPorIdentificador(String identificador) {
        return consultarUsuarioPort.buscarPorUsernameOuEmail(identificador)
                .map(usuario -> usuario.id());
    }

    @Override
    public Optional<String> buscarNomePorId(UUID id) {
        return consultarUsuarioPort.buscarPorId(id)
                .map(usuario -> usuario.nome() != null && !usuario.nome().isBlank()
                        ? usuario.nome()
                        : usuario.username());
    }
}