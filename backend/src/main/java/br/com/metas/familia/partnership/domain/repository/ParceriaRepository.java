package br.com.metas.familia.partnership.domain.repository;

import br.com.metas.familia.partnership.domain.enums.StatusParceria;
import br.com.metas.familia.partnership.domain.model.Parceria;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ParceriaRepository {

    Parceria salvar(Parceria parceria);

    Optional<Parceria> buscarPorId(UUID id);

    Optional<Parceria> buscarEntreUsuarios(UUID usuarioA, UUID usuarioB);

    List<Parceria> listarPorUsuarioEStatus(UUID usuarioId, StatusParceria status);

    List<Parceria> listarPendentesRecebidas(UUID destinatarioId);
}