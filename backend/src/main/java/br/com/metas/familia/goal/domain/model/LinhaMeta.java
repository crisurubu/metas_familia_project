package br.com.metas.familia.goal.domain.model;

import br.com.metas.familia.goal.domain.valueobject.ValorMonetario;
import br.com.metas.familia.shared.domain.exception.DominioException;

import java.time.Instant;
import java.util.UUID;

public class LinhaMeta {

    private final UUID id;
    private final UUID metaId;
    private final int numero;
    private final ValorMonetario valorDeposito;
    private final ValorMonetario valorAcumuladoTeorico;
    private boolean confirmada;
    private UUID confirmadaPor;
    private Instant confirmadaEm;

    public LinhaMeta(
            UUID id,
            UUID metaId,
            int numero,
            ValorMonetario valorDeposito,
            ValorMonetario valorAcumuladoTeorico,
            boolean confirmada,
            UUID confirmadaPor,
            Instant confirmadaEm
    ) {
        if (metaId == null) {
            throw new DominioException("A linha deve estar vinculada a uma meta.");
        }
        if (numero <= 0) {
            throw new DominioException("O número da linha deve ser maior que zero.");
        }
        if (valorDeposito == null) {
            throw new DominioException("O valor do depósito é obrigatório.");
        }
        if (valorAcumuladoTeorico == null) {
            throw new DominioException("O valor acumulado teórico é obrigatório.");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.metaId = metaId;
        this.numero = numero;
        this.valorDeposito = valorDeposito;
        this.valorAcumuladoTeorico = valorAcumuladoTeorico;
        this.confirmada = confirmada;
        this.confirmadaPor = confirmadaPor;
        this.confirmadaEm = confirmadaEm;
    }

    public static LinhaMeta criarNova(
            UUID metaId,
            int numero,
            ValorMonetario valorDeposito,
            ValorMonetario valorAcumuladoTeorico
    ) {
        return new LinhaMeta(
                UUID.randomUUID(),
                metaId,
                numero,
                valorDeposito,
                valorAcumuladoTeorico,
                false,
                null,
                null
        );
    }

    public void confirmar(UUID usuarioId) {
        if (usuarioId == null) {
            throw new DominioException("O usuário que confirmou o depósito é obrigatório.");
        }
        if (this.confirmada) {
            return;
        }
        this.confirmada = true;
        this.confirmadaPor = usuarioId;
        this.confirmadaEm = Instant.now();
    }

    public void desfazer() {
        this.confirmada = false;
        this.confirmadaPor = null;
        this.confirmadaEm = null;
    }

    public UUID getId() {
        return id;
    }

    public UUID getMetaId() {
        return metaId;
    }

    public int getNumero() {
        return numero;
    }

    public ValorMonetario getValorDeposito() {
        return valorDeposito;
    }

    public ValorMonetario getValorAcumuladoTeorico() {
        return valorAcumuladoTeorico;
    }

    public boolean isConfirmada() {
        return confirmada;
    }

    public UUID getConfirmadaPor() {
        return confirmadaPor;
    }

    public Instant getConfirmadaEm() {
        return confirmadaEm;
    }
}