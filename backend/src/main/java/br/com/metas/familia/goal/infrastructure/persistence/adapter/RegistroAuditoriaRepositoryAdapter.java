package br.com.metas.familia.goal.infrastructure.persistence.adapter;

import br.com.metas.familia.goal.domain.model.RegistroAuditoria;
import br.com.metas.familia.goal.domain.repository.RegistroAuditoriaRepository;
import br.com.metas.familia.goal.infrastructure.persistence.entity.RegistroAuditoriaEntity;
import br.com.metas.familia.goal.infrastructure.persistence.mapper.MetaMapper;
import br.com.metas.familia.goal.infrastructure.persistence.repository.RegistroAuditoriaJpaRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class RegistroAuditoriaRepositoryAdapter implements RegistroAuditoriaRepository {

    private final RegistroAuditoriaJpaRepository jpaRepository;
    private final MetaMapper mapper;

    public RegistroAuditoriaRepositoryAdapter(
            RegistroAuditoriaJpaRepository jpaRepository,
            MetaMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public RegistroAuditoria salvar(RegistroAuditoria registro) {
        RegistroAuditoriaEntity salvo = jpaRepository.save(mapper.toAuditoriaEntity(registro));
        return mapper.toAuditoriaDomain(salvo);
    }

    @Override
    public List<RegistroAuditoria> listarPorMeta(UUID metaId) {
        return jpaRepository.findByMetaIdOrderByOcorridoEmDesc(metaId).stream()
                .map(mapper::toAuditoriaDomain)
                .toList();
    }

    @Override
    public List<RegistroAuditoria> listarPorMetaEPeriodo(UUID metaId, Instant inicio, Instant fim) {
        return jpaRepository
                .findByMetaIdAndOcorridoEmGreaterThanEqualAndOcorridoEmLessThanOrderByOcorridoEmDesc(
                        metaId,
                        inicio,
                        fim
                )
                .stream()
                .map(mapper::toAuditoriaDomain)
                .toList();
    }
}