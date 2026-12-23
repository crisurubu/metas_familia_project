package br.com.metas.familia.goal.application.port;

import java.util.Optional;
import java.util.UUID;

public interface BuscarParticipantePort {
    Optional<UUID> buscarIdPorIdentificador(String identificador);
    Optional<String> buscarNomePorId(UUID id);
}