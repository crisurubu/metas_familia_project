package br.com.metas.familia.goal.application.service;

import br.com.metas.familia.goal.application.dto.MetaDetalheDto;
import br.com.metas.familia.goal.application.port.BuscarParticipantePort;
import br.com.metas.familia.goal.domain.model.Meta;
import br.com.metas.familia.goal.domain.repository.MetaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AdicionarParticipanteService {

    private final MetaRepository metaRepository;
    private final BuscarParticipantePort buscarParticipantePort;
    private final ConsultarMetaService consultarMetaService;

    public AdicionarParticipanteService(
            MetaRepository metaRepository,
            BuscarParticipantePort buscarParticipantePort,
            ConsultarMetaService consultarMetaService
    ) {
        this.metaRepository = metaRepository;
        this.buscarParticipantePort = buscarParticipantePort;
        this.consultarMetaService = consultarMetaService;
    }

    @Transactional
    public MetaDetalheDto executar(UUID metaId, UUID solicitanteId, String identificador) {
        Meta meta = metaRepository.buscarPorId(metaId)
                .orElseThrow(() -> new IllegalArgumentException("Meta não encontrada."));

        if (!meta.getDonoId().equals(solicitanteId)) {
            throw new IllegalStateException("Apenas o dono da meta pode adicionar participantes.");
        }

        UUID participanteId = buscarParticipantePort.buscarIdPorIdentificador(identificador.trim())
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com esse username ou e-mail."));

        meta.adicionarParticipante(participanteId);
        metaRepository.salvar(meta);

        return consultarMetaService.buscarPorId(metaId, solicitanteId);
    }

    @Transactional
    public void executarPorId(UUID metaId, UUID solicitanteId, UUID participanteId) {
        Meta meta = metaRepository.buscarPorId(metaId)
                .orElseThrow(() -> new IllegalArgumentException("Meta não encontrada."));

        if (!meta.getDonoId().equals(solicitanteId)) {
            throw new IllegalStateException("Apenas o dono da meta pode adicionar participantes.");
        }

        meta.adicionarParticipante(participanteId);
        metaRepository.salvar(meta);
    }
}