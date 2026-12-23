package br.com.metas.familia.partnership.infrastructure.persistence.mapper;

import br.com.metas.familia.partnership.domain.model.Parceria;
import br.com.metas.familia.partnership.infrastructure.persistence.entity.ParceriaEntity;
import org.springframework.stereotype.Component;

@Component
public class ParceriaMapper {

    public ParceriaEntity toEntity(Parceria domain) {
        ParceriaEntity entity = new ParceriaEntity();
        entity.setId(domain.getId());
        entity.setSolicitanteId(domain.getSolicitanteId());
        entity.setDestinatarioId(domain.getDestinatarioId());
        entity.setStatus(domain.getStatus());
        entity.setCriadoEm(domain.getCriadoEm());
        entity.setAtualizadoEm(domain.getAtualizadoEm());
        return entity;
    }

    public Parceria toDomain(ParceriaEntity entity) {
        return Parceria.restaurar(
                entity.getId(),
                entity.getSolicitanteId(),
                entity.getDestinatarioId(),
                entity.getStatus(),
                entity.getCriadoEm(),
                entity.getAtualizadoEm()
        );
    }
}