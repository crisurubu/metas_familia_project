package br.com.metas.familia.goal.application.service;

import br.com.metas.familia.goal.application.dto.MetaDetalheDto;
import br.com.metas.familia.goal.application.dto.MetaResumoDto;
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

    public ConsultarMetaService(MetaRepository metaRepository) {
        this.metaRepository = metaRepository;
    }

    public List<MetaResumoDto> listarPorParticipante(UUID usuarioId) {
        return metaRepository.listarPorParticipante(usuarioId).stream()
                .map(MetaResumoDto::de)
                .toList();
    }

    public MetaDetalheDto buscarPorId(UUID metaId, UUID usuarioId) {
        Meta meta = metaRepository.buscarPorIdEParticipante(metaId, usuarioId)
                .orElseThrow(() -> new MetaNaoEncontradaException("Meta não encontrada."));
        return MetaDetalheDto.de(meta);
    }
}