package br.com.metas.familia.goal.infrastructure.persistence.mapper;

import br.com.metas.familia.goal.domain.model.LinhaMeta;
import br.com.metas.familia.goal.domain.model.Meta;
import br.com.metas.familia.goal.domain.model.ParticipanteMeta;
import br.com.metas.familia.goal.domain.model.RegistroAuditoria;
import br.com.metas.familia.goal.domain.valueobject.ValorMonetario;
import br.com.metas.familia.goal.infrastructure.persistence.entity.LinhaMetaEntity;
import br.com.metas.familia.goal.infrastructure.persistence.entity.MetaEntity;
import br.com.metas.familia.goal.infrastructure.persistence.entity.ParticipanteMetaEntity;
import br.com.metas.familia.goal.infrastructure.persistence.entity.RegistroAuditoriaEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MetaMapper {

    public MetaEntity toEntity(Meta domain) {
        MetaEntity entity = new MetaEntity();
        entity.setId(domain.getId());
        entity.setTitulo(domain.getTitulo());
        entity.setValorAlvo(domain.getValorAlvo().valor());
        entity.setChavePix(domain.getChavePix());
        entity.setDonoId(domain.getDonoId());
        entity.setStatus(domain.getStatus());
        entity.setTipoMeta(domain.getTipoMeta());
        entity.setDataAlvo(domain.getDataAlvo());
        entity.setFrequencia(domain.getFrequencia());
        entity.setValorDivididoPorParticipante(domain.isValorDivididoPorParticipante());
        entity.setCriadoEm(domain.getCriadoEm());

        List<ParticipanteMetaEntity> participantesEntities = domain.getParticipantes().stream()
                .map(p -> toParticipanteEntity(p, entity))
                .toList();
        entity.setParticipantes(participantesEntities);

        List<LinhaMetaEntity> linhasEntities = domain.getLinhas().stream()
                .map(l -> toLinhaEntity(l, entity))
                .toList();
        entity.setLinhas(linhasEntities);

        return entity;
    }

    public Meta toDomain(MetaEntity entity) {
        List<ParticipanteMeta> participantes = entity.getParticipantes().stream()
                .map(this::toParticipanteDomain)
                .toList();

        List<LinhaMeta> linhas = entity.getLinhas().stream()
                .map(this::toLinhaDomain)
                .toList();

        return new Meta(
                entity.getId(),
                entity.getTitulo(),
                ValorMonetario.de(entity.getValorAlvo()),
                entity.getChavePix(),
                entity.getDonoId(),
                entity.getStatus(),
                entity.getTipoMeta(),
                entity.getDataAlvo(),
                entity.getFrequencia(),
                entity.isValorDivididoPorParticipante(),
                participantes,
                linhas,
                entity.getCriadoEm()
        );
    }

    public RegistroAuditoriaEntity toAuditoriaEntity(RegistroAuditoria domain) {
        RegistroAuditoriaEntity entity = new RegistroAuditoriaEntity();
        entity.setId(domain.getId());
        entity.setMetaId(domain.getMetaId());
        entity.setLinhaNumero(domain.getLinhaNumero());
        entity.setValor(domain.getValor().valor());
        entity.setUsuarioId(domain.getUsuarioId());
        entity.setAcao(domain.getAcao());
        entity.setOcorridoEm(domain.getOcorridoEm());
        entity.setLoteEstornoId(domain.getLoteEstornoId());
        return entity;
    }

    public RegistroAuditoria toAuditoriaDomain(RegistroAuditoriaEntity entity) {
        return new RegistroAuditoria(
                entity.getId(),
                entity.getMetaId(),
                entity.getLinhaNumero(),
                ValorMonetario.de(entity.getValor()),
                entity.getUsuarioId(),
                entity.getAcao(),
                entity.getOcorridoEm(),
                entity.getLoteEstornoId()
        );
    }

    private ParticipanteMetaEntity toParticipanteEntity(ParticipanteMeta domain, MetaEntity metaEntity) {
        ParticipanteMetaEntity entity = new ParticipanteMetaEntity();
        entity.setId(domain.getId());
        entity.setMeta(metaEntity);
        entity.setUsuarioId(domain.getUsuarioId());
        entity.setPapel(domain.getPapel());
        entity.setAdicionadoEm(domain.getAdicionadoEm());
        return entity;
    }

    private ParticipanteMeta toParticipanteDomain(ParticipanteMetaEntity entity) {
        return new ParticipanteMeta(
                entity.getId(),
                entity.getMeta().getId(),
                entity.getUsuarioId(),
                entity.getPapel(),
                entity.getAdicionadoEm()
        );
    }

    private LinhaMetaEntity toLinhaEntity(LinhaMeta domain, MetaEntity metaEntity) {
        LinhaMetaEntity entity = new LinhaMetaEntity();
        entity.setId(domain.getId());
        entity.setMeta(metaEntity);
        entity.setNumero(domain.getNumero());
        entity.setValorDeposito(domain.getValorDeposito().valor());
        entity.setValorAcumuladoTeorico(domain.getValorAcumuladoTeorico().valor());
        entity.setConfirmada(domain.isConfirmada());
        entity.setConfirmadaPor(domain.getConfirmadaPor());
        entity.setConfirmadaEm(domain.getConfirmadaEm());
        return entity;
    }

    private LinhaMeta toLinhaDomain(LinhaMetaEntity entity) {
        return new LinhaMeta(
                entity.getId(),
                entity.getMeta().getId(),
                entity.getNumero(),
                ValorMonetario.de(entity.getValorDeposito()),
                ValorMonetario.de(entity.getValorAcumuladoTeorico()),
                entity.isConfirmada(),
                entity.getConfirmadaPor(),
                entity.getConfirmadaEm()
        );
    }
}