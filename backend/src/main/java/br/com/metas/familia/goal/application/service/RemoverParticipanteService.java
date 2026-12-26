package br.com.metas.familia.goal.application.service;

import br.com.metas.familia.goal.application.dto.MetaDetalheDto;
import br.com.metas.familia.goal.application.dto.RemocaoParticipanteResultDto;
import br.com.metas.familia.goal.application.dto.RemocaoParticipanteResultDto.ItemEstornoDto;
import br.com.metas.familia.goal.application.port.BuscarParticipantePort;
import br.com.metas.familia.goal.domain.model.Meta;
import br.com.metas.familia.goal.domain.model.RegistroAuditoria;
import br.com.metas.familia.goal.domain.repository.MetaRepository;
import br.com.metas.familia.goal.domain.repository.RegistroAuditoriaRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class RemoverParticipanteService {

    private final MetaRepository metaRepository;
    private final RegistroAuditoriaRepository auditoriaRepository;
    private final BuscarParticipantePort buscarParticipantePort;
    private final ConsultarMetaService consultarMetaService;
    private final SimpMessagingTemplate messagingTemplate;

    public RemoverParticipanteService(
            MetaRepository metaRepository,
            RegistroAuditoriaRepository auditoriaRepository,
            BuscarParticipantePort buscarParticipantePort,
            ConsultarMetaService consultarMetaService,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.metaRepository = metaRepository;
        this.auditoriaRepository = auditoriaRepository;
        this.buscarParticipantePort = buscarParticipantePort;
        this.consultarMetaService = consultarMetaService;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public RemocaoParticipanteResultDto executar(
            UUID metaId,
            UUID solicitanteId,
            UUID participanteId,
            boolean desfazerDepositos
    ) {
        Meta meta = metaRepository.buscarPorId(metaId)
                .orElseThrow(() -> new IllegalArgumentException("Meta não encontrada."));

        if (!meta.getDonoId().equals(solicitanteId)) {
            throw new IllegalStateException("Apenas o dono da meta pode remover participantes.");
        }

        if (meta.getDonoId().equals(participanteId)) {
            throw new IllegalStateException("O dono da meta não pode ser removido.");
        }

        String nomeParticipante = buscarParticipantePort.buscarNomePorId(participanteId)
                .orElse("Participante");

        List<RegistroAuditoria> estornos = meta.removerParticipante(participanteId, desfazerDepositos);
        metaRepository.salvar(meta);

        for (RegistroAuditoria estorno : estornos) {
            auditoriaRepository.salvar(estorno);
        }

        BigDecimal totalEstornado = estornos.stream()
                .map(r -> r.getValor().valor())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<ItemEstornoDto> itensEstornados = estornos.stream()
                .map(r -> new ItemEstornoDto(r.getLinhaNumero(), r.getValor().valor()))
                .toList();

        MetaDetalheDto metaAtualizada = consultarMetaService.buscarPorId(metaId, solicitanteId);

        // Atualiza em tempo real via WebSocket para todos que estão com a meta aberta
        messagingTemplate.convertAndSend("/topic/metas/" + metaId, metaAtualizada);

        return new RemocaoParticipanteResultDto(
                metaAtualizada,
                desfazerDepositos && !estornos.isEmpty(),
                participanteId,
                nomeParticipante,
                totalEstornado,
                estornos.size(),
                Instant.now(),
                itensEstornados
        );
    }
}