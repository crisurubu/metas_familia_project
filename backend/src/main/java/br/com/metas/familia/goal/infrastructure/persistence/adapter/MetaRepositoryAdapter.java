package br.com.metas.familia.goal.infrastructure.persistence.adapter;

import br.com.metas.familia.goal.domain.model.Meta;
import br.com.metas.familia.goal.domain.repository.MetaRepository;
import br.com.metas.familia.goal.infrastructure.persistence.entity.MetaEntity;
import br.com.metas.familia.goal.infrastructure.persistence.mapper.MetaMapper;
import br.com.metas.familia.goal.infrastructure.persistence.repository.MetaJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class MetaRepositoryAdapter implements MetaRepository {

    private final MetaJpaRepository jpaRepository;
    private final MetaMapper mapper;

    public MetaRepositoryAdapter(MetaJpaRepository jpaRepository, MetaMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Meta salvar(Meta meta) {
        MetaEntity salvo = jpaRepository.save(mapper.toEntity(meta));
        return mapper.toDomain(salvo);
    }

    @Override
    public Optional<Meta> buscarPorId(UUID id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Meta> buscarPorIdEParticipante(UUID id, UUID usuarioId) {
        return jpaRepository.findByIdEParticipante(id, usuarioId)
                .map(mapper::toDomain);
    }

    @Override
    public List<Meta> listarPorParticipante(UUID usuarioId) {
        return jpaRepository.findAllByParticipanteOrderByCriadoEmDesc(usuarioId).stream()
                .map(mapper::toDomain)
                .toList();
    }
}