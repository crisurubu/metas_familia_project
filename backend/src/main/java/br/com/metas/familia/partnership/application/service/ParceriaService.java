package br.com.metas.familia.partnership.application.service;

import br.com.metas.familia.identity.application.port.ConsultarUsuarioPort;
import br.com.metas.familia.identity.application.port.dto.UsuarioPublicoDto;
import br.com.metas.familia.partnership.domain.enums.StatusParceria;
import br.com.metas.familia.partnership.domain.exception.ParceriaInvalidaException;
import br.com.metas.familia.partnership.domain.model.Parceria;
import br.com.metas.familia.partnership.domain.repository.ParceriaRepository;
import br.com.metas.familia.partnership.interfaces.dto.ParceriaResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ParceriaService {

    private final ParceriaRepository parceriaRepository;
    private final ConsultarUsuarioPort consultarUsuarioPort;

    public ParceriaService(
            ParceriaRepository parceriaRepository,
            ConsultarUsuarioPort consultarUsuarioPort
    ) {
        this.parceriaRepository = parceriaRepository;
        this.consultarUsuarioPort = consultarUsuarioPort;
    }

    @Transactional
    public ParceriaResponse solicitar(UUID solicitanteId, UUID destinatarioId) {
        if (solicitanteId.equals(destinatarioId)) {
            throw new ParceriaInvalidaException("Você não pode enviar uma solicitação de parceria para si mesmo.");
        }

        UsuarioPublicoDto destinatario = consultarUsuarioPort.buscarPorId(destinatarioId)
                .orElseThrow(() -> new ParceriaInvalidaException("Usuário destinatário não encontrado."));

        Optional<Parceria> existenteOpt = parceriaRepository.buscarEntreUsuarios(solicitanteId, destinatarioId);

        Parceria parceria;
        if (existenteOpt.isPresent()) {
            parceria = existenteOpt.get();
            if (parceria.getStatus() == StatusParceria.ACEITA) {
                throw new ParceriaInvalidaException("Vocês já são parceiros.");
            }
            if (parceria.getStatus() == StatusParceria.PENDENTE) {
                throw new ParceriaInvalidaException("Já existe uma solicitação de parceria pendente entre vocês.");
            }
            // Se estava RECUSADA, reativa voltando para PENDENTE
            parceria.reenviar(solicitanteId, destinatarioId);
        } else {
            parceria = Parceria.criarNova(solicitanteId, destinatarioId);
        }

        Parceria salva = parceriaRepository.salvar(parceria);
        return toResponse(salva, solicitanteId, destinatario);
    }

    @Transactional
    public ParceriaResponse aceitar(UUID parceriaId, UUID usuarioAutenticadoId) {
        Parceria parceria = parceriaRepository.buscarPorId(parceriaId)
                .orElseThrow(() -> new ParceriaInvalidaException("Solicitação de parceria não encontrada."));

        parceria.aceitar(usuarioAutenticadoId);
        Parceria salva = parceriaRepository.salvar(parceria);
        return toResponse(salva, usuarioAutenticadoId);
    }

    @Transactional
    public ParceriaResponse recusar(UUID parceriaId, UUID usuarioAutenticadoId) {
        Parceria parceria = parceriaRepository.buscarPorId(parceriaId)
                .orElseThrow(() -> new ParceriaInvalidaException("Solicitação de parceria não encontrada."));

        parceria.recusar(usuarioAutenticadoId);
        Parceria salva = parceriaRepository.salvar(parceria);
        return toResponse(salva, usuarioAutenticadoId);
    }

    @Transactional(readOnly = true)
    public List<ParceriaResponse> listarAceitas(UUID usuarioId) {
        return parceriaRepository.listarPorUsuarioEStatus(usuarioId, StatusParceria.ACEITA)
                .stream()
                .map(p -> toResponse(p, usuarioId))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ParceriaResponse> listarPendentesRecebidas(UUID usuarioId) {
        return parceriaRepository.listarPendentesRecebidas(usuarioId)
                .stream()
                .map(p -> toResponse(p, usuarioId))
                .toList();
    }

    @Transactional
    public void garantirParceriaAceitaViaConvite(UUID remetenteId, UUID convidadoId) {
        Optional<Parceria> existenteOpt = parceriaRepository.buscarEntreUsuarios(remetenteId, convidadoId);
        if (existenteOpt.isPresent()) {
            Parceria existente = existenteOpt.get();
            if (existente.getStatus() != StatusParceria.ACEITA) {
                existente.forcarAceiteViaConvite();
                parceriaRepository.salvar(existente);
            }
            return;
        }
        Parceria nova = Parceria.criarJaAceita(remetenteId, convidadoId);
        parceriaRepository.salvar(nova);
    }

    private ParceriaResponse toResponse(Parceria parceria, UUID usuarioAutenticadoId) {
        boolean enviadaPorMim = parceria.getSolicitanteId().equals(usuarioAutenticadoId);
        UUID outroUsuarioId = enviadaPorMim ? parceria.getDestinatarioId() : parceria.getSolicitanteId();

        UsuarioPublicoDto parceiro = consultarUsuarioPort.buscarPorId(outroUsuarioId)
                .orElse(null);

        return new ParceriaResponse(
                parceria.getId(),
                parceiro,
                parceria.getStatus(),
                enviadaPorMim,
                parceria.getCriadoEm(),
                parceria.getAtualizadoEm()
        );
    }

    private ParceriaResponse toResponse(
            Parceria parceria,
            UUID usuarioAutenticadoId,
            UsuarioPublicoDto parceiro
    ) {
        boolean enviadaPorMim = parceria.getSolicitanteId().equals(usuarioAutenticadoId);
        return new ParceriaResponse(
                parceria.getId(),
                parceiro,
                parceria.getStatus(),
                enviadaPorMim,
                parceria.getCriadoEm(),
                parceria.getAtualizadoEm()
        );
    }
}