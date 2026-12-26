package br.com.metas.familia.goal.infrastructure.persistence.adapter;

import br.com.metas.familia.goal.domain.model.LinhaMeta;
import br.com.metas.familia.goal.domain.model.Meta;
import br.com.metas.familia.goal.domain.model.ParticipanteMeta;
import br.com.metas.familia.goal.domain.repository.MetaRepository;
import br.com.metas.familia.goal.infrastructure.persistence.entity.LinhaMetaEntity;
import br.com.metas.familia.goal.infrastructure.persistence.entity.MetaEntity;
import br.com.metas.familia.goal.infrastructure.persistence.entity.ParticipanteMetaEntity;
import br.com.metas.familia.goal.infrastructure.persistence.mapper.MetaMapper;
import br.com.metas.familia.goal.infrastructure.persistence.repository.MetaJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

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
        Optional<MetaEntity> existenteOpt = jpaRepository.findById(meta.getId());

        if (existenteOpt.isEmpty()) {
            MetaEntity salvo = jpaRepository.save(mapper.toEntity(meta));
            return mapper.toDomain(salvo);
        }

        MetaEntity entity = existenteOpt.get();
        entity.setTitulo(meta.getTitulo());
        entity.setValorAlvo(meta.getValorAlvo().valor());
        entity.setChavePix(meta.getChavePix());
        entity.setStatus(meta.getStatus());
        entity.setTipoMeta(meta.getTipoMeta());
        entity.setDataAlvo(meta.getDataAlvo());
        entity.setFrequencia(meta.getFrequencia());
        entity.setValorDivididoPorParticipante(meta.isValorDivididoPorParticipante());

        atualizarParticipantes(entity, meta.getParticipantes());
        atualizarLinhas(entity, meta.getLinhas());

        MetaEntity salvo = jpaRepository.save(entity);
        return mapper.toDomain(salvo);
    }

    private void atualizarParticipantes(MetaEntity metaEntity, List<ParticipanteMeta> participantesDomain) {
        Set<UUID> idsNoDominio = participantesDomain.stream()
                .map(ParticipanteMeta::getId)
                .collect(Collectors.toSet());

        // Dispara o DELETE no PostgreSQL graças ao orphanRemoval = true
        metaEntity.getParticipantes().removeIf(pEntity -> !idsNoDominio.contains(pEntity.getId()));

        Map<UUID, ParticipanteMetaEntity> existentes = metaEntity.getParticipantes().stream()
                .collect(Collectors.toMap(ParticipanteMetaEntity::getId, Function.identity()));

        for (ParticipanteMeta p : participantesDomain) {
            ParticipanteMetaEntity pEntity = existentes.get(p.getId());
            if (pEntity != null) {
                pEntity.setPapel(p.getPapel());
            } else {
                ParticipanteMetaEntity novo = new ParticipanteMetaEntity();
                novo.setId(p.getId());
                novo.setMeta(metaEntity);
                novo.setUsuarioId(p.getUsuarioId());
                novo.setPapel(p.getPapel());
                novo.setAdicionadoEm(p.getAdicionadoEm());
                metaEntity.getParticipantes().add(novo);
            }
        }
    }

    private void atualizarLinhas(MetaEntity metaEntity, List<LinhaMeta> linhasDomain) {
        Set<UUID> idsNoDominio = linhasDomain.stream()
                .map(LinhaMeta::getId)
                .collect(Collectors.toSet());

        // Remove linhas antigas em aberto que foram substituídas no recálculo (orphanRemoval = true)
        boolean removeuLinhas = metaEntity.getLinhas().removeIf(lEntity -> !idsNoDominio.contains(lEntity.getId()));
        if (removeuLinhas) {
            // Força o DELETE no PostgreSQL antes dos novos INSERTs para não violar (meta_id, numero)
            jpaRepository.flush();
        }

        Map<UUID, LinhaMetaEntity> existentes = metaEntity.getLinhas().stream()
                .collect(Collectors.toMap(LinhaMetaEntity::getId, Function.identity()));

        for (LinhaMeta l : linhasDomain) {
            LinhaMetaEntity lEntity = existentes.get(l.getId());
            if (lEntity != null) {
                // Atualiza apenas a entidade gerenciada — o Hibernate mantém o @Version real
                lEntity.setConfirmada(l.isConfirmada());
                lEntity.setConfirmadaPor(l.getConfirmadaPor());
                lEntity.setConfirmadaEm(l.getConfirmadaEm());
            } else {
                LinhaMetaEntity nova = new LinhaMetaEntity();
                nova.setId(l.getId());
                nova.setMeta(metaEntity);
                nova.setNumero(l.getNumero());
                nova.setValorDeposito(l.getValorDeposito().valor());
                nova.setValorAcumuladoTeorico(l.getValorAcumuladoTeorico().valor());
                nova.setConfirmada(l.isConfirmada());
                nova.setConfirmadaPor(l.getConfirmadaPor());
                nova.setConfirmadaEm(l.getConfirmadaEm());
                metaEntity.getLinhas().add(nova);
            }
        }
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