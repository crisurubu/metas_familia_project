package br.com.metas.familia.goal.domain.model;

import br.com.metas.familia.goal.domain.exception.MetaInativaException;
import br.com.metas.familia.goal.domain.exception.ParcelaNaoEncontradaException;
import br.com.metas.familia.goal.domain.model.enums.StatusMeta;
import br.com.metas.familia.goal.domain.valueobject.ValorMonetario;
import br.com.metas.familia.shared.domain.exception.DominioException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Meta {

    private final UUID id;
    private String titulo;
    private final ValorMonetario valorAlvo;
    private String chavePix;
    private final UUID donoId;
    private StatusMeta status;
    private final List<ParticipanteMeta> participantes;
    private final List<LinhaMeta> linhas;
    private final Instant criadoEm;

    public Meta(
            UUID id,
            String titulo,
            ValorMonetario valorAlvo,
            String chavePix,
            UUID donoId,
            StatusMeta status,
            List<ParticipanteMeta> participantes,
            List<LinhaMeta> linhas,
            Instant criadoEm
    ) {
        if (donoId == null) {
            throw new DominioException("A meta deve possuir um dono.");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new DominioException("O título da meta é obrigatório.");
        }
        if (valorAlvo == null) {
            throw new DominioException("O valor alvo da meta é obrigatório.");
        }
        if (chavePix == null || chavePix.isBlank()) {
            throw new DominioException("A chave PIX é obrigatória.");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.titulo = titulo.trim();
        this.valorAlvo = valorAlvo;
        this.chavePix = chavePix.trim();
        this.donoId = donoId;
        this.status = status != null ? status : StatusMeta.ATIVA;
        this.participantes = new ArrayList<>(participantes != null ? participantes : List.of());
        this.linhas = new ArrayList<>(linhas != null ? linhas : List.of());
        this.criadoEm = criadoEm != null ? criadoEm : Instant.now();
    }

    public static Meta criarComTabelaProgressiva(
            String titulo,
            String chavePix,
            UUID donoId,
            ValorMonetario valorAlvo
    ) {
        if (valorAlvo == null) {
            throw new DominioException("O valor alvo da meta é obrigatório.");
        }

        UUID metaId = UUID.randomUUID();
        List<LinhaMeta> linhasGeradas = new ArrayList<>();
        BigDecimal alvo = valorAlvo.valor();
        BigDecimal acumuladoTeorico = BigDecimal.ZERO;
        BigDecimal valorAtual = BigDecimal.ONE;
        int numeroLinha = 1;

        while (acumuladoTeorico.compareTo(alvo) < 0) {
            BigDecimal restante = alvo.subtract(acumuladoTeorico);
            BigDecimal valorDeposito = valorAtual.compareTo(restante) <= 0 ? valorAtual : restante;
            ValorMonetario vo = ValorMonetario.de(valorDeposito);
            acumuladoTeorico = acumuladoTeorico.add(vo.valor());
            linhasGeradas.add(LinhaMeta.criarNova(metaId, numeroLinha, vo, ValorMonetario.de(acumuladoTeorico)));
            valorAtual = valorAtual.add(BigDecimal.ONE);
            numeroLinha++;
        }

        ParticipanteMeta dono = ParticipanteMeta.criarDono(metaId, donoId);

        return new Meta(
                metaId,
                titulo,
                valorAlvo,
                chavePix,
                donoId,
                StatusMeta.ATIVA,
                List.of(dono),
                linhasGeradas,
                Instant.now()
        );
    }

    public void adicionarParticipante(UUID usuarioId) {
        if (usuarioId == null) {
            throw new DominioException("O usuário participante é obrigatório.");
        }
        boolean jaExiste = participantes.stream()
                .anyMatch(p -> p.getUsuarioId().equals(usuarioId));
        if (jaExiste) {
            return;
        }
        participantes.add(ParticipanteMeta.criarParceiro(this.id, usuarioId));
    }

    public void removerParticipante(UUID usuarioId) {
        removerParticipante(usuarioId, false);
    }

    public List<RegistroAuditoria> removerParticipante(UUID usuarioId, boolean desfazerDepositos) {
        if (usuarioId == null) {
            throw new DominioException("O usuário participante é obrigatório.");
        }
        if (this.donoId.equals(usuarioId)) {
            throw new DominioException("O dono da meta não pode ser removido.");
        }
        boolean removido = participantes.removeIf(p -> p.getUsuarioId().equals(usuarioId));
        if (!removido) {
            throw new DominioException("Participante não encontrado nesta meta.");
        }

        List<RegistroAuditoria> estornos = new ArrayList<>();
        if (desfazerDepositos) {
            for (LinhaMeta linha : linhas) {
                if (linha.isConfirmada() && usuarioId.equals(linha.getConfirmadaPor())) {
                    linha.desfazer();
                    estornos.add(RegistroAuditoria.depositoDesfeito(
                            this.id,
                            linha.getNumero(),
                            linha.getValorDeposito(),
                            usuarioId
                    ));
                }
            }
            if (!estornos.isEmpty() && this.status == StatusMeta.CONCLUIDA) {
                this.status = StatusMeta.ATIVA;
            }
        }
        return estornos;
    }

    public RegistroAuditoria confirmarDeposito(int numeroLinha, UUID usuarioId) {
        validarAtiva();
        validarParticipante(usuarioId);
        LinhaMeta linha = buscarLinhaPorNumero(numeroLinha);
        linha.confirmar(usuarioId);
        verificarConclusao();
        return RegistroAuditoria.depositoConfirmado(
                this.id,
                linha.getNumero(),
                linha.getValorDeposito(),
                usuarioId
        );
    }

    public RegistroAuditoria desfazerDeposito(int numeroLinha, UUID usuarioId) {
        if (this.status == StatusMeta.CANCELADA) {
            throw new MetaInativaException("Não é possível alterar uma meta cancelada.");
        }
        validarParticipante(usuarioId);
        LinhaMeta linha = buscarLinhaPorNumero(numeroLinha);
        linha.desfazer();
        if (this.status == StatusMeta.CONCLUIDA) {
            this.status = StatusMeta.ATIVA;
        }
        return RegistroAuditoria.depositoDesfeito(
                this.id,
                linha.getNumero(),
                linha.getValorDeposito(),
                usuarioId
        );
    }

    public void cancelar() {
        if (this.status == StatusMeta.CANCELADA) {
            return;
        }
        this.status = StatusMeta.CANCELADA;
    }

    public boolean possuiParticipante(UUID usuarioId) {
        return donoId.equals(usuarioId) || participantes.stream()
                .anyMatch(p -> p.getUsuarioId().equals(usuarioId));
    }

    public BigDecimal getValorAcumulado() {
        return linhas.stream()
                .filter(LinhaMeta::isConfirmada)
                .map(l -> l.getValorDeposito().valor())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validarAtiva() {
        if (this.status != StatusMeta.ATIVA) {
            throw new MetaInativaException("A meta não está ativa para registrar depósitos.");
        }
    }

    private void validarParticipante(UUID usuarioId) {
        if (!possuiParticipante(usuarioId)) {
            throw new DominioException("Usuário não tem permissão para alterar esta meta.");
        }
    }

    private LinhaMeta buscarLinhaPorNumero(int numero) {
        return linhas.stream()
                .filter(l -> l.getNumero() == numero)
                .findFirst()
                .orElseThrow(() -> new ParcelaNaoEncontradaException("Linha número " + numero + " não encontrada nesta meta."));
    }

    private void verificarConclusao() {
        boolean todasConfirmadas = !linhas.isEmpty() && linhas.stream().allMatch(LinhaMeta::isConfirmada);
        if (todasConfirmadas) {
            this.status = StatusMeta.CONCLUIDA;
        }
    }

    public UUID getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public ValorMonetario getValorAlvo() {
        return valorAlvo;
    }

    public String getChavePix() {
        return chavePix;
    }

    public UUID getDonoId() {
        return donoId;
    }

    public StatusMeta getStatus() {
        return status;
    }

    public List<ParticipanteMeta> getParticipantes() {
        return Collections.unmodifiableList(participantes);
    }

    public List<LinhaMeta> getLinhas() {
        return Collections.unmodifiableList(linhas);
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}