package br.com.metas.familia.partnership.infrastructure.persistence.mapper;

import br.com.metas.familia.partnership.domain.model.Convite;
import br.com.metas.familia.partnership.infrastructure.persistence.entity.ConviteEntity;
import org.springframework.stereotype.Component;

@Component
public class ConviteMapper {

    public ConviteEntity toEntity(Convite domain) {
        ConviteEntity entity = new ConviteEntity();
        entity.setId(domain.getId());
        entity.setToken(domain.getToken());
        entity.setRemetenteId(domain.getRemetenteId());
        entity.setTelefoneDestino(domain.getTelefoneDestino());
        entity.setEmailDestino(domain.getEmailDestino());
        entity.setMetaId(domain.getMetaId());
        entity.setStatus(domain.getStatus());
        entity.setExpiraEm(domain.getExpiraEm());
        entity.setCriadoEm(domain.getCriadoEm());
        return entity;
    }

    public Convite toDomain(ConviteEntity entity) {
        return Convite.restaurar(
                entity.getId(),
                entity.getToken(),
                entity.getRemetenteId(),
                entity.getTelefoneDestino(),
                entity.getEmailDestino(),
                entity.getMetaId(),
                entity.getStatus(),
                entity.getExpiraEm(),
                entity.getCriadoEm()
        );
    }
}