package br.com.metas.familia.goal.domain.model;

import br.com.metas.familia.goal.domain.model.enums.AcaoAuditoria;
import br.com.metas.familia.goal.domain.valueobject.ValorMonetario;
import br.com.metas.familia.shared.domain.exception.DominioException;

import java.time.Instant;
import java.util.UUID;

public class RegistroAuditoria {

    private final UUID id;
    private final UUID metaId;
    private final int linhaNumero;
    private final ValorMonetario valor;
    private final UUID usuarioId;
    private final AcaoAuditoria acao;
    private final Instant ocorridoEm;
    private final UUID loteEstornoId;

    // Construtor legado (mantém compatibilidade com o código atual)
    public RegistroAuditoria(
            UUID id,
            UUID metaId,
            int linhaNumero,
            ValorMonetario valor,
            UUID usuarioId,
            AcaoAuditoria acao,
            Instant ocorridoEm
    ) {
        this(id, metaId, linhaNumero, valor, usuarioId, acao, ocorridoEm, null);
    }

    public RegistroAuditoria(
            UUID id,
            UUID metaId,
            int linhaNumero,
            ValorMonetario valor,
            UUID usuarioId,
            AcaoAuditoria acao,
            Instant ocorridoEm,
            UUID loteEstornoId
    ) {
        if (metaId == null) {
            throw new DominioException("A meta do registro de auditoria é obrigatória.");
        }
        if (linhaNumero <= 0) {
            throw new DominioException("O número da linha deve ser maior que zero.");
        }
        if (valor == null) {
            throw new DominioException("O valor do registro de auditoria é obrigatório.");
        }
        if (usuarioId == null) {
            throw new DominioException("O usuário do registro de auditoria é obrigatório.");
        }
        if (acao == null) {
            throw new DominioException("A ação do registro de auditoria é obrigatória.");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.metaId = metaId;
        this.linhaNumero = linhaNumero;
        this.valor = valor;
        this.usuarioId = usuarioId;
        this.acao = acao;
        this.ocorridoEm = ocorridoEm != null ? ocorridoEm : Instant.now();
        this.loteEstornoId = loteEstornoId;
    }

    public static RegistroAuditoria depositoConfirmado(UUID metaId, int linhaNumero, ValorMonetario valor, UUID usuarioId) {
        return new RegistroAuditoria(UUID.randomUUID(), metaId, linhaNumero, valor, usuarioId, AcaoAuditoria.DEPOSITO_CONFIRMADO, Instant.now(), null);
    }

    public static RegistroAuditoria depositoDesfeito(UUID metaId, int linhaNumero, ValorMonetario valor, UUID usuarioId) {
        return new RegistroAuditoria(UUID.randomUUID(), metaId, linhaNumero, valor, usuarioId, AcaoAuditoria.DEPOSITO_DESFEITO, Instant.now(), null);
    }

    public static RegistroAuditoria depositoEstornadoEmLote(UUID metaId, int linhaNumero, ValorMonetario valor, UUID usuarioId, UUID loteEstornoId) {
        return new RegistroAuditoria(UUID.randomUUID(), metaId, linhaNumero, valor, usuarioId, AcaoAuditoria.DEPOSITO_DESFEITO, Instant.now(), loteEstornoId);
    }

    public UUID getId() {
        return id;
    }

    public UUID getMetaId() {
        return metaId;
    }

    public int getLinhaNumero() {
        return linhaNumero;
    }

    public ValorMonetario getValor() {
        return valor;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public AcaoAuditoria getAcao() {
        return acao;
    }

    public Instant getOcorridoEm() {
        return ocorridoEm;
    }

    public UUID getLoteEstornoId() {
        return loteEstornoId;
    }
}