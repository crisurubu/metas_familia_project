package br.com.metas.familia.goal.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "linhas_meta")
public class LinhaMetaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meta_id", nullable = false)
    private MetaEntity meta;

    @Column(name = "numero", nullable = false)
    private int numero;

    @Column(name = "valor_deposito", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorDeposito;

    @Column(name = "valor_acumulado_teorico", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorAcumuladoTeorico;

    @Column(name = "confirmada", nullable = false)
    private boolean confirmada;

    @Column(name = "confirmada_por")
    private UUID confirmadaPor;

    @Column(name = "confirmada_em")
    private Instant confirmadaEm;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public LinhaMetaEntity() {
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

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public BigDecimal getValorDeposito() {
        return valorDeposito;
    }

    public void setValorDeposito(BigDecimal valorDeposito) {
        this.valorDeposito = valorDeposito;
    }

    public BigDecimal getValorAcumuladoTeorico() {
        return valorAcumuladoTeorico;
    }

    public void setValorAcumuladoTeorico(BigDecimal valorAcumuladoTeorico) {
        this.valorAcumuladoTeorico = valorAcumuladoTeorico;
    }

    public boolean isConfirmada() {
        return confirmada;
    }

    public void setConfirmada(boolean confirmada) {
        this.confirmada = confirmada;
    }

    public UUID getConfirmadaPor() {
        return confirmadaPor;
    }

    public void setConfirmadaPor(UUID confirmadaPor) {
        this.confirmadaPor = confirmadaPor;
    }

    public Instant getConfirmadaEm() {
        return confirmadaEm;
    }

    public void setConfirmadaEm(Instant confirmadaEm) {
        this.confirmadaEm = confirmadaEm;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}