package br.com.metas.familia.goal.interfaces.controller;

import br.com.metas.familia.goal.application.dto.CriarMetaCommand;
import br.com.metas.familia.goal.application.dto.MetaDetalheDto;
import br.com.metas.familia.goal.application.dto.MetaResumoDto;
import br.com.metas.familia.goal.application.service.AdicionarParticipanteService;
import br.com.metas.familia.goal.application.service.CancelarMetaService;
import br.com.metas.familia.goal.application.service.ConsultarMetaService;
import br.com.metas.familia.goal.application.service.CriarMetaService;
import br.com.metas.familia.goal.application.service.GerenciarLinhaMetaService;
import br.com.metas.familia.goal.interfaces.dto.AdicionarParticipanteRequest;
import br.com.metas.familia.goal.interfaces.dto.CriarMetaRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/metas")
@Tag(name = "Metas", description = "Gestão de metas familiares e tabela progressiva de desafio")
public class MetaController {

    private final CriarMetaService criarMetaService;
    private final ConsultarMetaService consultarMetaService;
    private final GerenciarLinhaMetaService gerenciarLinhaMetaService;
    private final CancelarMetaService cancelarMetaService;
    private final AdicionarParticipanteService adicionarParticipanteService;

    public MetaController(
            CriarMetaService criarMetaService,
            ConsultarMetaService consultarMetaService,
            GerenciarLinhaMetaService gerenciarLinhaMetaService,
            CancelarMetaService cancelarMetaService,
            AdicionarParticipanteService adicionarParticipanteService
    ) {
        this.criarMetaService = criarMetaService;
        this.consultarMetaService = consultarMetaService;
        this.gerenciarLinhaMetaService = gerenciarLinhaMetaService;
        this.cancelarMetaService = cancelarMetaService;
        this.adicionarParticipanteService = adicionarParticipanteService;
    }

    @PostMapping
    @Operation(summary = "Criar nova meta com tabela progressiva")
    public ResponseEntity<MetaDetalheDto> criar(
            @Valid @RequestBody CriarMetaRequest request,
            Authentication authentication
    ) {
        UUID donoId = extrairUsuarioId(authentication);
        CriarMetaCommand command = new CriarMetaCommand(
                donoId,
                request.titulo(),
                request.chavePix(),
                request.valorAlvo()
        );
        MetaDetalheDto criada = criarMetaService.executar(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @GetMapping
    @Operation(summary = "Listar todas as metas do usuário autenticado")
    public ResponseEntity<List<MetaResumoDto>> listar(Authentication authentication) {
        UUID usuarioId = extrairUsuarioId(authentication);
        return ResponseEntity.ok(consultarMetaService.listarPorParticipante(usuarioId));
    }

    @GetMapping("/{metaId}")
    @Operation(summary = "Buscar detalhes de uma meta com participantes e linhas")
    public ResponseEntity<MetaDetalheDto> buscarPorId(
            @PathVariable UUID metaId,
            Authentication authentication
    ) {
        UUID usuarioId = extrairUsuarioId(authentication);
        return ResponseEntity.ok(consultarMetaService.buscarPorId(metaId, usuarioId));
    }

    @PostMapping("/{metaId}/participantes")
    @Operation(summary = "Adicionar participante a uma meta pelo username ou e-mail")
    public ResponseEntity<MetaDetalheDto> adicionarParticipante(
            @PathVariable UUID metaId,
            @Valid @RequestBody AdicionarParticipanteRequest request,
            Authentication authentication
    ) {
        UUID solicitanteId = extrairUsuarioId(authentication);
        return ResponseEntity.ok(
                adicionarParticipanteService.executar(metaId, solicitanteId, request.identificador())
        );
    }

    @PatchMapping("/{metaId}/linhas/{numero}/confirmar")
    @Operation(summary = "Confirmar depósito de uma linha da tabela progressiva")
    public ResponseEntity<MetaDetalheDto> confirmarDeposito(
            @PathVariable UUID metaId,
            @PathVariable int numero,
            Authentication authentication
    ) {
        UUID usuarioId = extrairUsuarioId(authentication);
        return ResponseEntity.ok(gerenciarLinhaMetaService.confirmar(metaId, usuarioId, numero));
    }

    @PatchMapping("/{metaId}/linhas/{numero}/desfazer")
    @Operation(summary = "Desfazer depósito de uma linha da tabela progressiva")
    public ResponseEntity<MetaDetalheDto> desfazerDeposito(
            @PathVariable UUID metaId,
            @PathVariable int numero,
            Authentication authentication
    ) {
        UUID usuarioId = extrairUsuarioId(authentication);
        return ResponseEntity.ok(gerenciarLinhaMetaService.desfazer(metaId, usuarioId, numero));
    }

    @DeleteMapping("/{metaId}")
    @Operation(summary = "Cancelar uma meta")
    public ResponseEntity<MetaDetalheDto> cancelar(
            @PathVariable UUID metaId,
            Authentication authentication
    ) {
        UUID usuarioId = extrairUsuarioId(authentication);
        return ResponseEntity.ok(cancelarMetaService.executar(metaId, usuarioId));
    }

    private UUID extrairUsuarioId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}