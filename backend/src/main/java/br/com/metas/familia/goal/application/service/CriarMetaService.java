package br.com.metas.familia.goal.application.service;

import br.com.metas.familia.goal.application.dto.CriarMetaCommand;
import br.com.metas.familia.goal.application.dto.MetaDetalheDto;
import br.com.metas.familia.goal.domain.model.Meta;
import br.com.metas.familia.goal.domain.model.enums.TipoMeta;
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
        TipoMeta tipo = command.tipoMeta() != null ? command.tipoMeta() : TipoMeta.PROGRESSIVA;
        ValorMonetario valorAlvo = ValorMonetario.de(command.valorAlvo());

        Meta meta = switch (tipo) {
            case PARCELADA_POR_PRAZO -> Meta.criarParceladaPorPrazo(
                    command.titulo(),
                    command.chavePix(),
                    command.donoId(),
                    valorAlvo,
                    command.dataAlvo(),
                    command.frequencia(),
                    command.valorDivididoPorParticipante()
            );
            case DIVISAO_IGUAL -> Meta.criarComDivisaoIgual(
                    command.titulo(),
                    command.chavePix(),
                    command.donoId(),
                    valorAlvo
            );
            case PROGRESSIVA -> Meta.criarComTabelaProgressiva(
                    command.titulo(),
                    command.chavePix(),
                    command.donoId(),
                    valorAlvo
            );
        };

        Meta salva = metaRepository.salvar(meta);
        return consultarMetaService.buscarPorId(salva.getId(), command.donoId());
    }
}