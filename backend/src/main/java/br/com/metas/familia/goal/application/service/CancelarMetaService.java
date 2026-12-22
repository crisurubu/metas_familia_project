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

    public CancelarMetaService(MetaRepository metaRepository) {
        this.metaRepository = metaRepository;
    }

    @Transactional
    public MetaDetalheDto executar(UUID metaId, UUID usuarioId) {
        Meta meta = metaRepository.buscarPorIdEParticipante(metaId, usuarioId)
                .orElseThrow(() -> new MetaNaoEncontradaException("Meta não encontrada."));
        meta.cancelar();
        return MetaDetalheDto.de(metaRepository.salvar(meta));
    }
}