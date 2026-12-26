package br.com.metas.familia.goal.infrastructure.persistence.entity;

import br.com.metas.familia.goal.domain.model.enums.FrequenciaMeta;
import br.com.metas.familia.goal.domain.model.enums.StatusMeta;
import br.com.metas.familia.goal.domain.model.enums.TipoMeta;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "metas")
public class MetaEntity {

    @Id
    private UUID id;

    @Column(name = "titulo", nullable = false, length = 140)
    private String titulo;

    @Column(name = "valor_alvo", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorAlvo;

    @Column(name = "chave_pix", nullable = false, length = 160)
    private String chavePix;

    @Column(name = "dono_id", nullable = false)
    private UUID donoId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusMeta status;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_meta", nullable = false, length = 30)
    private TipoMeta tipoMeta = TipoMeta.PROGRESSIVA;

    @Column(name = "data_alvo")
    private LocalDate dataAlvo;

    @Enumerated(EnumType.STRING)
    @Column(name = "frequencia", length = 20)
    private FrequenciaMeta frequencia;

    @Column(name = "valor_dividido_por_participante", nullable = false)
    private boolean valorDivididoPorParticipante = false;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @OneToMany(mappedBy = "meta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ParticipanteMetaEntity> participantes = new ArrayList<>();

    @OneToMany(mappedBy = "meta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("numero ASC")
    private List<LinhaMetaEntity> linhas = new ArrayList<>();

    public MetaEntity() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public BigDecimal getValorAlvo() {
        return valorAlvo;
    }

    public void setValorAlvo(BigDecimal valorAlvo) {
        this.valorAlvo = valorAlvo;
    }

    public String getChavePix() {
        return chavePix;
    }

    public void setChavePix(String chavePix) {
        this.chavePix = chavePix;
    }

    public UUID getDonoId() {
        return donoId;
    }

    public void setDonoId(UUID donoId) {
        this.donoId = donoId;
    }

    public StatusMeta getStatus() {
        return status;
    }

    public void setStatus(StatusMeta status) {
        this.status = status;
    }

    public TipoMeta getTipoMeta() {
        return tipoMeta;
    }

    public void setTipoMeta(TipoMeta tipoMeta) {
        this.tipoMeta = tipoMeta;
    }

    public LocalDate getDataAlvo() {
        return dataAlvo;
    }

    public void setDataAlvo(LocalDate dataAlvo) {
        this.dataAlvo = dataAlvo;
    }

    public FrequenciaMeta getFrequencia() {
        return frequencia;
    }

    public void setFrequencia(FrequenciaMeta frequencia) {
        this.frequencia = frequencia;
    }

    public boolean isValorDivididoPorParticipante() {
        return valorDivididoPorParticipante;
    }

    public void setValorDivididoPorParticipante(boolean valorDivididoPorParticipante) {
        this.valorDivididoPorParticipante = valorDivididoPorParticipante;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(Instant criadoEm) {
        this.criadoEm = criadoEm;
    }

    public List<ParticipanteMetaEntity> getParticipantes() {
        return participantes;
    }

    public void setParticipantes(List<ParticipanteMetaEntity> participantes) {
        this.participantes = participantes;
    }

    public List<LinhaMetaEntity> getLinhas() {
        return linhas;
    }

    public void setLinhas(List<LinhaMetaEntity> linhas) {
        this.linhas = linhas;
    }
}