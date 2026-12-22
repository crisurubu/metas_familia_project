package br.com.metas.familia.goal.domain.repository;

import br.com.metas.familia.goal.domain.model.Meta;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MetaRepository {
    Meta salvar(Meta meta);
    Optional<Meta> buscarPorId(UUID id);
    Optional<Meta> buscarPorIdEParticipante(UUID id, UUID usuarioId);
    List<Meta> listarPorParticipante(UUID usuarioId);
}