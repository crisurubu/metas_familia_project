package br.com.metas.familia.goal.application.service;

import br.com.metas.familia.goal.application.dto.MetaDetalheDto;
import br.com.metas.familia.goal.domain.exception.MetaNaoEncontradaException;
import br.com.metas.familia.goal.domain.model.Meta;
import br.com.metas.familia.goal.domain.model.RegistroAuditoria;
import br.com.metas.familia.goal.domain.repository.MetaRepository;
import br.com.metas.familia.goal.domain.repository.RegistroAuditoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GerenciarLinhaMetaService {

    private final MetaRepository metaRepository;
    private final RegistroAuditoriaRepository auditoriaRepository;
    private final ConsultarMetaService consultarMetaService;

    public GerenciarLinhaMetaService(
            MetaRepository metaRepository,
            RegistroAuditoriaRepository auditoriaRepository,
            ConsultarMetaService consultarMetaService
    ) {
        this.metaRepository = metaRepository;
        this.auditoriaRepository = auditoriaRepository;
        this.consultarMetaService = consultarMetaService;
    }

    @Transactional
    public MetaDetalheDto confirmar(UUID metaId, UUID usuarioId, int numeroLinha) {
        Meta meta = metaRepository.buscarPorIdEParticipante(metaId, usuarioId)
                .orElseThrow(() -> new MetaNaoEncontradaException("Meta não encontrada."));
        RegistroAuditoria registro = meta.confirmarDeposito(numeroLinha, usuarioId);
        Meta salva = metaRepository.salvar(meta);
        auditoriaRepository.salvar(registro);
        return consultarMetaService.buscarPorId(salva.getId(), usuarioId);
    }

    @Transactional
    public MetaDetalheDto desfazer(UUID metaId, UUID usuarioId, int numeroLinha) {
        Meta meta = metaRepository.buscarPorIdEParticipante(metaId, usuarioId)
                .orElseThrow(() -> new MetaNaoEncontradaException("Meta não encontrada."));
        RegistroAuditoria registro = meta.desfazerDeposito(numeroLinha, usuarioId);
        Meta salva = metaRepository.salvar(meta);
        auditoriaRepository.salvar(registro);
        return consultarMetaService.buscarPorId(salva.getId(), usuarioId);
    }
}