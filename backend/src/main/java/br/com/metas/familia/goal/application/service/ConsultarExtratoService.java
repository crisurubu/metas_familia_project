package br.com.metas.familia.goal.application.service;

import br.com.metas.familia.goal.application.dto.EstornoLoteDto;
import br.com.metas.familia.goal.application.dto.ExtratoItemDto;
import br.com.metas.familia.goal.application.dto.ExtratoMensalDto;
import br.com.metas.familia.goal.application.port.BuscarParticipantePort;
import br.com.metas.familia.goal.domain.exception.MetaNaoEncontradaException;
import br.com.metas.familia.goal.domain.model.Meta;
import br.com.metas.familia.goal.domain.model.RegistroAuditoria;
import br.com.metas.familia.goal.domain.model.enums.AcaoAuditoria;
import br.com.metas.familia.goal.domain.repository.MetaRepository;
import br.com.metas.familia.goal.domain.repository.RegistroAuditoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ConsultarExtratoService {

    private static final ZoneId ZONA_BRASIL = ZoneId.of("America/Sao_Paulo");

    private final MetaRepository metaRepository;
    private final RegistroAuditoriaRepository auditoriaRepository;
    private final BuscarParticipantePort buscarParticipantePort;

    public ConsultarExtratoService(
            MetaRepository metaRepository,
            RegistroAuditoriaRepository auditoriaRepository,
            BuscarParticipantePort buscarParticipantePort
    ) {
        this.metaRepository = metaRepository;
        this.auditoriaRepository = auditoriaRepository;
        this.buscarParticipantePort = buscarParticipantePort;
    }

    public ExtratoMensalDto consultar(UUID metaId, UUID usuarioId, int ano, int mes) {
        if (mes < 1 || mes > 12) {
            throw new IllegalArgumentException("O mês deve estar entre 1 e 12.");
        }

        Meta meta = metaRepository.buscarPorIdEParticipante(metaId, usuarioId)
                .orElseThrow(() -> new MetaNaoEncontradaException("Meta não encontrada."));

        YearMonth yearMonth = YearMonth.of(ano, mes);
        Instant inicio = yearMonth.atDay(1).atStartOfDay(ZONA_BRASIL).toInstant();
        Instant fim = yearMonth.plusMonths(1).atDay(1).atStartOfDay(ZONA_BRASIL).toInstant();

        List<RegistroAuditoria> registros = auditoriaRepository.listarPorMetaEPeriodo(metaId, inicio, fim);

        Map<UUID, String> cacheNomes = new HashMap<>();
        BigDecimal totalConfirmado = BigDecimal.ZERO;
        BigDecimal totalDesfeito = BigDecimal.ZERO;
        int qtdConfirmados = 0;
        int qtdDesfeitos = 0;

        for (RegistroAuditoria r : registros) {
            BigDecimal valor = r.getValor().valor();
            if (r.getAcao() == AcaoAuditoria.DEPOSITO_CONFIRMADO) {
                totalConfirmado = totalConfirmado.add(valor);
                qtdConfirmados++;
            } else if (r.getAcao() == AcaoAuditoria.DEPOSITO_DESFEITO) {
                totalDesfeito = totalDesfeito.add(valor);
                qtdDesfeitos++;
            }
        }

        List<ExtratoItemDto> itens = registros.stream()
                .map(r -> new ExtratoItemDto(
                        r.getId(),
                        r.getLinhaNumero(),
                        r.getValor().valor(),
                        r.getUsuarioId(),
                        cacheNomes.computeIfAbsent(r.getUsuarioId(), this::resolverNome),
                        r.getAcao(),
                        r.getOcorridoEm(),
                        r.getLoteEstornoId()
                ))
                .toList();

        // Agrupa os estornos feitos em lote (remoção de parceiro com estorno)
        Map<UUID, List<ExtratoItemDto>> porLote = new LinkedHashMap<>();
        for (ExtratoItemDto item : itens) {
            if (item.acao() == AcaoAuditoria.DEPOSITO_DESFEITO && item.loteEstornoId() != null) {
                porLote.computeIfAbsent(item.loteEstornoId(), k -> new java.util.ArrayList<>()).add(item);
            }
        }

        List<EstornoLoteDto> estornosAgrupados = porLote.entrySet().stream()
                .map(entry -> {
                    UUID loteId = entry.getKey();
                    List<ExtratoItemDto> itensDoLote = entry.getValue().stream()
                            .sorted(Comparator.comparingInt(ExtratoItemDto::linhaNumero))
                            .toList();

                    ExtratoItemDto primeiro = itensDoLote.get(0);
                    BigDecimal totalLote = itensDoLote.stream()
                            .map(ExtratoItemDto::valor)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    Instant ocorridoEm = itensDoLote.stream()
                            .map(ExtratoItemDto::ocorridoEm)
                            .max(Instant::compareTo)
                            .orElse(primeiro.ocorridoEm());

                    return new EstornoLoteDto(
                            loteId,
                            primeiro.usuarioId(),
                            primeiro.usuarioNome(),
                            totalLote,
                            itensDoLote.size(),
                            ocorridoEm,
                            itensDoLote
                    );
                })
                .sorted(Comparator.comparing(EstornoLoteDto::ocorridoEm).reversed())
                .toList();

        return new ExtratoMensalDto(
                meta.getId(),
                meta.getTitulo(),
                ano,
                mes,
                totalConfirmado,
                totalDesfeito,
                totalConfirmado.subtract(totalDesfeito),
                qtdConfirmados,
                qtdDesfeitos,
                itens,
                estornosAgrupados
        );
    }

    private String resolverNome(UUID usuarioId) {
        return buscarParticipantePort.buscarNomePorId(usuarioId)
                .orElse("Usuário");
    }
}