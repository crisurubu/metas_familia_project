package br.com.metas.familia.goal.infrastructure.persistence.entity;

import br.com.metas.familia.goal.domain.model.enums.PapelParticipante;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "participantes_meta")
public class ParticipanteMetaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meta_id", nullable = false)
    private MetaEntity meta;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(name = "papel", nullable = false, length = 20)
    private PapelParticipante papel;

    @Column(name = "adicionado_em", nullable = false)
    private Instant adicionadoEm;

    public ParticipanteMetaEntity() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public MetaEntity getMeta() {
        return meta;
    }

    public void setMeta(MetaEntity meta) {
        this.meta = meta;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(UUID usuarioId) {
        this.usuarioId = usuarioId;
    }

    public PapelParticipante getPapel() {
        return papel;
    }

    public void setPapel(PapelParticipante papel) {
        this.papel = papel;
    }

    public Instant getAdicionadoEm() {
        return adicionadoEm;
    }

    public void setAdicionadoEm(Instant adicionadoEm) {
        this.adicionadoEm = adicionadoEm;
    }
}