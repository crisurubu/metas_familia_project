package br.com.metas.familia.goal.application.service;

import br.com.metas.familia.goal.application.dto.CriarMetaCommand;
import br.com.metas.familia.goal.application.dto.MetaDetalheDto;
import br.com.metas.familia.goal.domain.model.Meta;
import br.com.metas.familia.goal.domain.repository.MetaRepository;
import br.com.metas.familia.goal.domain.valueobject.ValorMonetario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CriarMetaService {

    private final MetaRepository metaRepository;
    private final ConsultarMetaService consultarMetaService;

    public CriarMetaService(
            MetaRepository metaRepository,
            ConsultarMetaService consultarMetaService
    ) {
        this.metaRepository = metaRepository;
        this.consultarMetaService = consultarMetaService;
    }

    @Transactional
    public MetaDetalheDto executar(CriarMetaCommand command) {
        Meta meta = Meta.criarComTabelaProgressiva(
                command.titulo(),
                command.chavePix(),
                command.donoId(),
                ValorMonetario.de(command.valorAlvo())
        );

        Meta salva = metaRepository.salvar(meta);
        return consultarMetaService.buscarPorId(salva.getId(), command.donoId());
    }
}