package br.com.metas.familia.goal.infrastructure.persistence.entity;

import br.com.metas.familia.goal.domain.model.enums.AcaoAuditoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "registros_auditoria")
public class RegistroAuditoriaEntity {

    @Id
    private UUID id;

    @Column(name = "meta_id", nullable = false)
    private UUID metaId;

    @Column(name = "linha_numero", nullable = false)
    private int linhaNumero;

    @Column(name = "valor", nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(name = "acao", nullable = false, length = 30)
    private AcaoAuditoria acao;

    @Column(name = "ocorrido_em", nullable = false)
    private Instant ocorridoEm;

    @Column(name = "lote_estorno_id")
    private UUID loteEstornoId;

    public RegistroAuditoriaEntity() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getMetaId() {
        return metaId;
    }

    public void setMetaId(UUID metaId) {
        this.metaId = metaId;
    }

    public int getLinhaNumero() {
        return linhaNumero;
    }

    public void setLinhaNumero(int linhaNumero) {
        this.linhaNumero = linhaNumero;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(UUID usuarioId) {
        this.usuarioId = usuarioId;
    }

    public AcaoAuditoria getAcao() {
        return acao;
    }

    public void setAcao(AcaoAuditoria acao) {
        this.acao = acao;
    }

    public Instant getOcorridoEm() {
        return ocorridoEm;
    }

    public void setOcorridoEm(Instant ocorridoEm) {
        this.ocorridoEm = ocorridoEm;
    }

    public UUID getLoteEstornoId() {
        return loteEstornoId;
    }

    public void setLoteEstornoId(UUID loteEstornoId) {
        this.loteEstornoId = loteEstornoId;
    }
}