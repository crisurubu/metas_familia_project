package br.com.metas.familia.partnership.application.service;

import br.com.metas.familia.goal.application.service.AdicionarParticipanteService;
import br.com.metas.familia.goal.domain.model.Meta;
import br.com.metas.familia.goal.domain.repository.MetaRepository;
import br.com.metas.familia.identity.application.port.ConsultarUsuarioPort;
import br.com.metas.familia.identity.application.port.dto.UsuarioPublicoDto;
import br.com.metas.familia.identity.domain.valueobject.Telefone;
import br.com.metas.familia.partnership.domain.exception.ConviteInvalidoException;
import br.com.metas.familia.partnership.domain.model.Convite;
import br.com.metas.familia.partnership.domain.repository.ConviteRepository;
import br.com.metas.familia.partnership.interfaces.dto.ConviteResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class ConviteService {

    private final ConviteRepository conviteRepository;
    private final ParceriaService parceriaService;
    private final ConsultarUsuarioPort consultarUsuarioPort;
    private final AdicionarParticipanteService adicionarParticipanteService;
    private final MetaRepository metaRepository;

    public ConviteService(
            ConviteRepository conviteRepository,
            ParceriaService parceriaService,
            ConsultarUsuarioPort consultarUsuarioPort,
            AdicionarParticipanteService adicionarParticipanteService,
            MetaRepository metaRepository
    ) {
        this.conviteRepository = conviteRepository;
        this.parceriaService = parceriaService;
        this.consultarUsuarioPort = consultarUsuarioPort;
        this.adicionarParticipanteService = adicionarParticipanteService;
        this.metaRepository = metaRepository;
    }

    @Transactional
    public ConviteResponse criar(
            UUID remetenteId,
            String telefoneDestino,
            String emailDestino,
            UUID metaId
    ) {
        String telefoneNormalizado = null;
        if (telefoneDestino != null && !telefoneDestino.isBlank()) {
            telefoneNormalizado = new Telefone(telefoneDestino).getValor();
        }

        Convite convite = Convite.criarNovo(remetenteId, telefoneNormalizado, emailDestino, metaId);
        Convite salvo = conviteRepository.salvar(convite);
        return toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public ConviteResponse buscarPorToken(String token) {
        Convite convite = conviteRepository.buscarPorToken(token)
                .orElseThrow(() -> new ConviteInvalidoException("Convite não encontrado."));
        return toResponse(convite);
    }

    @Transactional
    public ConviteResponse aceitar(String token, UUID usuarioQueAceitouId) {
        Convite convite = conviteRepository.buscarPorToken(token)
                .orElseThrow(() -> new ConviteInvalidoException("Convite não encontrado."));

        convite.aceitar(usuarioQueAceitouId);
        Convite salvo = conviteRepository.salvar(convite);

        // 1. Cria ou ativa a parceria automaticamente entre remetente e convidado
        parceriaService.garantirParceriaAceitaViaConvite(salvo.getRemetenteId(), usuarioQueAceitouId);

        // 2. Se o convite veio de uma meta específica, já adiciona o usuário nela
        if (salvo.getMetaId() != null) {
            adicionarParticipanteService.executarPorId(
                    salvo.getMetaId(),
                    salvo.getRemetenteId(),
                    usuarioQueAceitouId
            );
        }

        return toResponse(salvo);
    }

    @Transactional
    public ConviteResponse recusar(String token, UUID usuarioQueRecusouId) {
        Convite convite = conviteRepository.buscarPorToken(token)
                .orElseThrow(() -> new ConviteInvalidoException("Convite não encontrado."));

        convite.recusar(usuarioQueRecusouId);
        Convite salvo = conviteRepository.salvar(convite);
        return toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public List<ConviteResponse> listarEnviados(UUID remetenteId) {
        return conviteRepository.listarPorRemetente(remetenteId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ConviteResponse> listarRecebidos(UUID usuarioId) {
        UsuarioPublicoDto usuario = consultarUsuarioPort.buscarPorId(usuarioId)
                .orElseThrow(() -> new ConviteInvalidoException("Usuário não encontrado."));

        String email = (usuario.email() != null && !usuario.email().isBlank())
                ? usuario.email().trim()
                : null;

        String telefone = null;
        if (usuario.telefone() != null && !usuario.telefone().isBlank()) {
            String apenasDigitos = usuario.telefone().replaceAll("\\D", "");
            if (!apenasDigitos.isEmpty()) {
                telefone = apenasDigitos.length() > 11
                        ? apenasDigitos.substring(apenasDigitos.length() - 11)
                        : apenasDigitos;
            }
        }

        if (email == null && telefone == null) {
            return List.of();
        }

        return conviteRepository.listarRecebidosPendentes(email, telefone)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ConviteResponse toResponse(Convite convite) {
        UsuarioPublicoDto remetente = consultarUsuarioPort.buscarPorId(convite.getRemetenteId())
                .orElse(null);

        String metaTitulo = null;
        BigDecimal metaValorAlvo = null;

        if (convite.getMetaId() != null) {
            Meta meta = metaRepository.buscarPorId(convite.getMetaId()).orElse(null);
            if (meta != null) {
                metaTitulo = meta.getTitulo();
                metaValorAlvo = meta.getValorAlvo() != null ? meta.getValorAlvo().valor() : null;
            }
        }

        return new ConviteResponse(
                convite.getId(),
                convite.getToken(),
                remetente,
                convite.getTelefoneDestino(),
                convite.getEmailDestino(),
                convite.getMetaId(),
                metaTitulo,
                metaValorAlvo,
                convite.getStatus(),
                convite.getExpiraEm(),
                convite.getCriadoEm()
        );
    }
}