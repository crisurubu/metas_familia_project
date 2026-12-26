package br.com.metas.familia.partnership.interfaces.controller;

import br.com.metas.familia.partnership.application.service.ConviteService;
import br.com.metas.familia.partnership.interfaces.dto.ConviteResponse;
import br.com.metas.familia.partnership.interfaces.dto.CriarConviteRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/convites")
@Tag(name = "Convites", description = "Convites via link e WhatsApp")
public class ConviteController {

    private final ConviteService conviteService;

    public ConviteController(ConviteService conviteService) {
        this.conviteService = conviteService;
    }

    @PostMapping
    @Operation(summary = "Gerar novo convite com token único")
    public ResponseEntity<ConviteResponse> criar(
            @RequestBody CriarConviteRequest request,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        ConviteResponse response = conviteService.criar(
                usuarioId,
                request.telefoneDestino(),
                request.emailDestino(),
                request.metaId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/enviados")
    @Operation(summary = "Listar convites enviados pelo usuário autenticado")
    public ResponseEntity<List<ConviteResponse>> listarEnviados(Authentication authentication) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(conviteService.listarEnviados(usuarioId));
    }

    @GetMapping("/recebidos")
    @Operation(summary = "Listar convites pendentes recebidos pelo usuário autenticado")
    public ResponseEntity<List<ConviteResponse>> listarRecebidos(Authentication authentication) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(conviteService.listarRecebidos(usuarioId));
    }

    @GetMapping("/{token}")
    @Operation(summary = "Consultar detalhes de um convite pelo token (rota pública)")
    public ResponseEntity<ConviteResponse> buscarPorToken(@PathVariable String token) {
        return ResponseEntity.ok(conviteService.buscarPorToken(token));
    }

    @PostMapping("/{token}/aceitar")
    @Operation(summary = "Aceitar convite pelo token")
    public ResponseEntity<ConviteResponse> aceitar(
            @PathVariable String token,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(conviteService.aceitar(token, usuarioId));
    }

    @PostMapping("/{token}/recusar")
    @Operation(summary = "Recusar convite pelo token")
    public ResponseEntity<ConviteResponse> recusar(
            @PathVariable String token,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(conviteService.recusar(token, usuarioId));
    }
}