package br.com.metas.familia.goal.application.service;

import br.com.metas.familia.goal.application.dto.MetaDetalheDto;
import br.com.metas.familia.goal.application.dto.MetaResumoDto;
import br.com.metas.familia.goal.application.dto.ParticipanteMetaDto;
import br.com.metas.familia.goal.application.port.BuscarParticipantePort;
import br.com.metas.familia.goal.domain.exception.MetaNaoEncontradaException;
import br.com.metas.familia.goal.domain.model.Meta;
import br.com.metas.familia.goal.domain.repository.MetaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ConsultarMetaService {

    private final MetaRepository metaRepository;
    private final BuscarParticipantePort buscarParticipantePort;

    public ConsultarMetaService(
            MetaRepository metaRepository,
            BuscarParticipantePort buscarParticipantePort
    ) {
        this.metaRepository = metaRepository;
        this.buscarParticipantePort = buscarParticipantePort;
    }

    public List<MetaResumoDto> listarPorParticipante(UUID usuarioId) {
        return metaRepository.listarPorParticipante(usuarioId).stream()
                .map(meta -> {
                    String donoNome = resolverNome(meta.getDonoId());
                    List<MetaResumoDto.ParticipanteDto> participantes = meta.getParticipantes().stream()
                            .map(p -> new MetaResumoDto.ParticipanteDto(
                                    p.getUsuarioId(),
                                    resolverNome(p.getUsuarioId())
                            ))
                            .toList();
                    return MetaResumoDto.de(meta, donoNome, participantes);
                })
                .toList();
    }

    public MetaDetalheDto buscarPorId(UUID metaId, UUID usuarioId) {
        Meta meta = metaRepository.buscarPorIdEParticipante(metaId, usuarioId)
                .orElseThrow(() -> new MetaNaoEncontradaException("Meta não encontrada."));

        String donoNome = resolverNome(meta.getDonoId());
        List<ParticipanteMetaDto> participantes = meta.getParticipantes().stream()
                .map(p -> ParticipanteMetaDto.de(p, resolverNome(p.getUsuarioId())))
                .toList();

        return MetaDetalheDto.de(meta, donoNome, participantes);
    }

    private String resolverNome(UUID usuarioId) {
        return buscarParticipantePort.buscarNomePorId(usuarioId)
                .orElse("Usuário");
    }
}