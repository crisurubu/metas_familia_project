package br.com.metas.familia.partnership.infrastructure.persistence.adapter;

import br.com.metas.familia.partnership.domain.enums.StatusParceria;
import br.com.metas.familia.partnership.domain.model.Parceria;
import br.com.metas.familia.partnership.domain.repository.ParceriaRepository;
import br.com.metas.familia.partnership.infrastructure.persistence.entity.ParceriaEntity;
import br.com.metas.familia.partnership.infrastructure.persistence.mapper.ParceriaMapper;
import br.com.metas.familia.partnership.infrastructure.persistence.repository.ParceriaJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ParceriaRepositoryAdapter implements ParceriaRepository {

    private final ParceriaJpaRepository jpaRepository;
    private final ParceriaMapper mapper;

    public ParceriaRepositoryAdapter(ParceriaJpaRepository jpaRepository, ParceriaMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Parceria salvar(Parceria parceria) {
        ParceriaEntity salva = jpaRepository.save(mapper.toEntity(parceria));
        return mapper.toDomain(salva);
    }

    @Override
    public Optional<Parceria> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Parceria> buscarEntreUsuarios(UUID usuarioA, UUID usuarioB) {
        return jpaRepository.buscarEntreUsuarios(usuarioA, usuarioB).map(mapper::toDomain);
    }

    @Override
    public List<Parceria> listarPorUsuarioEStatus(UUID usuarioId, StatusParceria status) {
        return jpaRepository.listarPorUsuarioEStatus(usuarioId, status)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Parceria> listarPendentesRecebidas(UUID destinatarioId) {
        return jpaRepository.findByDestinatarioIdAndStatusOrderByCriadoEmDesc(
                        destinatarioId,
                        StatusParceria.PENDENTE
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}