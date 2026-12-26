package br.com.metas.familia.goal.domain.model;

import br.com.metas.familia.goal.domain.exception.MetaInativaException;
import br.com.metas.familia.goal.domain.exception.ParcelaNaoEncontradaException;
import br.com.metas.familia.goal.domain.model.enums.FrequenciaMeta;
import br.com.metas.familia.goal.domain.model.enums.StatusMeta;
import br.com.metas.familia.goal.domain.model.enums.TipoMeta;
import br.com.metas.familia.goal.domain.valueobject.ValorMonetario;
import br.com.metas.familia.shared.domain.exception.DominioException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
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
    private final TipoMeta tipoMeta;
    private final LocalDate dataAlvo;
    private final FrequenciaMeta frequencia;
    private final boolean valorDivididoPorParticipante;
    private final List<ParticipanteMeta> participantes;
    private final List<LinhaMeta> linhas;
    private final Instant criadoEm;

    // ============================================================
    // Construtores
    // ============================================================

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
        this(
                id,
                titulo,
                valorAlvo,
                chavePix,
                donoId,
                status,
                TipoMeta.PROGRESSIVA,
                null,
                null,
                false,
                participantes,
                linhas,
                criadoEm
        );
    }

    public Meta(
            UUID id,
            String titulo,
            ValorMonetario valorAlvo,
            String chavePix,
            UUID donoId,
            StatusMeta status,
            TipoMeta tipoMeta,
            LocalDate dataAlvo,
            FrequenciaMeta frequencia,
            boolean valorDivididoPorParticipante,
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
        this.tipoMeta = tipoMeta != null ? tipoMeta : TipoMeta.PROGRESSIVA;
        this.dataAlvo = dataAlvo;
        this.frequencia = frequencia;
        this.valorDivididoPorParticipante = valorDivididoPorParticipante;
        this.participantes = new ArrayList<>(participantes != null ? participantes : List.of());
        this.linhas = new ArrayList<>(linhas != null ? linhas : List.of());
        this.criadoEm = criadoEm != null ? criadoEm : Instant.now();
    }

    // ============================================================
    // Factory Methods
    // ============================================================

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
                TipoMeta.PROGRESSIVA,
                null,
                null,
                false,
                List.of(dono),
                linhasGeradas,
                Instant.now()
        );
    }

    public static Meta criarParceladaPorPrazo(
            String titulo,
            String chavePix,
            UUID donoId,
            ValorMonetario valorAlvo,
            LocalDate dataAlvo,
            FrequenciaMeta frequencia,
            boolean valorDivididoPorParticipante
    ) {
        if (valorAlvo == null) {
            throw new DominioException("O valor alvo da meta é obrigatório.");
        }
        if (dataAlvo == null || !dataAlvo.isAfter(LocalDate.now())) {
            throw new DominioException("A data alvo deve ser uma data futura.");
        }
        if (frequencia == null) {
            throw new DominioException("A frequência de depósito é obrigatória.");
        }

        UUID metaId = UUID.randomUUID();
        ParticipanteMeta dono = ParticipanteMeta.criarDono(metaId, donoId);
        int totalParcelas = calcularQuantidadePeriodos(LocalDate.now(), dataAlvo, frequencia);

        List<LinhaMeta> linhasGeradas = gerarParcelasIguais(
                metaId,
                1,
                totalParcelas,
                valorAlvo.valor(),
                BigDecimal.ZERO
        );

        return new Meta(
                metaId,
                titulo,
                valorAlvo,
                chavePix,
                donoId,
                StatusMeta.ATIVA,
                TipoMeta.PARCELADA_POR_PRAZO,
                dataAlvo,
                frequencia,
                valorDivididoPorParticipante,
                List.of(dono),
                linhasGeradas,
                Instant.now()
        );
    }

    public static Meta criarComDivisaoIgual(
            String titulo,
            String chavePix,
            UUID donoId,
            ValorMonetario valorAlvo
    ) {
        if (valorAlvo == null) {
            throw new DominioException("O valor alvo da meta é obrigatório.");
        }

        UUID metaId = UUID.randomUUID();
        ParticipanteMeta dono = ParticipanteMeta.criarDono(metaId, donoId);

        List<LinhaMeta> linhasGeradas = gerarParcelasIguais(
                metaId,
                1,
                1,
                valorAlvo.valor(),
                BigDecimal.ZERO
        );

        return new Meta(
                metaId,
                titulo,
                valorAlvo,
                chavePix,
                donoId,
                StatusMeta.ATIVA,
                TipoMeta.DIVISAO_IGUAL,
                null,
                null,
                true,
                List.of(dono),
                linhasGeradas,
                Instant.now()
        );
    }

    // ============================================================
    // Participantes e Recálculo
    // ============================================================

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

        if (this.tipoMeta == TipoMeta.DIVISAO_IGUAL && this.status != StatusMeta.CANCELADA) {
            recalcularLinhasEmAberto();
        }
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
            UUID loteEstornoId = UUID.randomUUID();
            for (LinhaMeta linha : linhas) {
                if (linha.isConfirmada() && usuarioId.equals(linha.getConfirmadaPor())) {
                    linha.desfazer();
                    estornos.add(RegistroAuditoria.depositoEstornadoEmLote(
                            this.id,
                            linha.getNumero(),
                            linha.getValorDeposito(),
                            usuarioId,
                            loteEstornoId
                    ));
                }
            }
            if (!estornos.isEmpty() && this.status == StatusMeta.CONCLUIDA) {
                this.status = StatusMeta.ATIVA;
            }
        }

        if (this.tipoMeta != TipoMeta.PROGRESSIVA) {
            recalcularLinhasEmAberto();
        }

        return estornos;
    }

    public void recalcularLinhasEmAberto() {
        if (this.tipoMeta == TipoMeta.PROGRESSIVA) {
            return;
        }

        List<LinhaMeta> confirmadas = new ArrayList<>();
        int quantidadeEmAberto = 0;
        int maiorNumeroConfirmado = 0;
        BigDecimal acumuladoConfirmado = BigDecimal.ZERO;

        for (LinhaMeta linha : linhas) {
            if (linha.isConfirmada()) {
                confirmadas.add(linha);
                acumuladoConfirmado = acumuladoConfirmado.add(linha.getValorDeposito().valor());
                if (linha.getNumero() > maiorNumeroConfirmado) {
                    maiorNumeroConfirmado = linha.getNumero();
                }
            } else {
                quantidadeEmAberto++;
            }
        }

        BigDecimal restante = valorAlvo.valor().subtract(acumuladoConfirmado);
        linhas.clear();
        linhas.addAll(confirmadas);

        if (restante.compareTo(BigDecimal.ZERO) > 0) {
            int parcelas = (this.tipoMeta == TipoMeta.DIVISAO_IGUAL)
                    ? Math.max(1, participantes.size() - confirmadas.size())
                    : Math.max(1, quantidadeEmAberto);

            linhas.addAll(gerarParcelasIguais(
                    this.id,
                    maiorNumeroConfirmado + 1,
                    parcelas,
                    restante,
                    acumuladoConfirmado
            ));
        }
    }

    // ============================================================
    // Depósitos e Ciclo de Vida
    // ============================================================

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

    // ============================================================
    // Helpers Privados
    // ============================================================

    private static int calcularQuantidadePeriodos(LocalDate inicio, LocalDate fim, FrequenciaMeta frequencia) {
        long periodos = switch (frequencia) {
            case MENSAL -> ChronoUnit.MONTHS.between(inicio.withDayOfMonth(1), fim.withDayOfMonth(1)) + 1;
            case QUINZENAL -> Math.max(1, ChronoUnit.DAYS.between(inicio, fim) / 15);
            case SEMANAL -> Math.max(1, ChronoUnit.WEEKS.between(inicio, fim));
        };
        return (int) Math.max(1, periodos);
    }

    private static List<LinhaMeta> gerarParcelasIguais(
            UUID metaId,
            int numeroInicial,
            int quantidadeParcelas,
            BigDecimal valorRestante,
            BigDecimal acumuladoInicial
    ) {
        List<LinhaMeta> geradas = new ArrayList<>();
        if (quantidadeParcelas <= 0 || valorRestante.compareTo(BigDecimal.ZERO) <= 0) {
            return geradas;
        }

        BigDecimal valorBase = valorRestante.divide(
                BigDecimal.valueOf(quantidadeParcelas),
                2,
                RoundingMode.DOWN
        );
        BigDecimal acumuladoTeorico = acumuladoInicial;
        BigDecimal somaGerada = BigDecimal.ZERO;

        for (int i = 0; i < quantidadeParcelas; i++) {
            boolean ehUltima = (i == quantidadeParcelas - 1);
            BigDecimal valorParcela = ehUltima
                    ? valorRestante.subtract(somaGerada)
                    : valorBase;

            if (valorParcela.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            somaGerada = somaGerada.add(valorParcela);
            acumuladoTeorico = acumuladoTeorico.add(valorParcela);
            geradas.add(LinhaMeta.criarNova(
                    metaId,
                    numeroInicial + i,
                    ValorMonetario.de(valorParcela),
                    ValorMonetario.de(acumuladoTeorico)
            ));
        }
        return geradas;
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

    // ============================================================
    // Getters
    // ============================================================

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

    public TipoMeta getTipoMeta() {
        return tipoMeta;
    }

    public LocalDate getDataAlvo() {
        return dataAlvo;
    }

    public FrequenciaMeta getFrequencia() {
        return frequencia;
    }

    public boolean isValorDivididoPorParticipante() {
        return valorDivididoPorParticipante;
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