package br.com.metas.familia.goal.application.service;

import br.com.metas.familia.goal.application.dto.MetaDetalheDto;
import br.com.metas.familia.goal.domain.exception.MetaNaoEncontradaException;
import br.com.metas.familia.goal.domain.model.Meta;
import br.com.metas.familia.goal.domain.repository.MetaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CancelarMetaService {

    private final MetaRepository metaRepository;
    private final ConsultarMetaService consultarMetaService;

    public CancelarMetaService(
            MetaRepository metaRepository,
            ConsultarMetaService consultarMetaService
    ) {
        this.metaRepository = metaRepository;
        this.consultarMetaService = consultarMetaService;
    }

    @Transactional
    public MetaDetalheDto executar(UUID metaId, UUID usuarioId) {
        Meta meta = metaRepository.buscarPorIdEParticipante(metaId, usuarioId)
                .orElseThrow(() -> new MetaNaoEncontradaException("Meta não encontrada."));
        meta.cancelar();
        Meta salva = metaRepository.salvar(meta);
        return consultarMetaService.buscarPorId(salva.getId(), usuarioId);
    }
}