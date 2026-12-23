package br.com.metas.familia.partnership.interfaces.controller;

import br.com.metas.familia.partnership.application.service.ParceriaService;
import br.com.metas.familia.partnership.interfaces.dto.ParceriaResponse;
import br.com.metas.familia.partnership.interfaces.dto.SolicitarParceriaRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
@RequestMapping("/api/parceiros")
@Tag(name = "Parceiros", description = "Rede de parceiros do usuário")
public class ParceiroController {

    private final ParceriaService parceriaService;

    public ParceiroController(ParceriaService parceriaService) {
        this.parceriaService = parceriaService;
    }

    @GetMapping
    @Operation(summary = "Listar parceiros aceitos do usuário autenticado")
    public ResponseEntity<List<ParceriaResponse>> listarAceitos(Authentication authentication) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(parceriaService.listarAceitas(usuarioId));
    }

    @GetMapping("/pendentes")
    @Operation(summary = "Listar solicitações de parceria pendentes recebidas")
    public ResponseEntity<List<ParceriaResponse>> listarPendentes(Authentication authentication) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(parceriaService.listarPendentesRecebidas(usuarioId));
    }

    @PostMapping("/solicitar")
    @Operation(summary = "Enviar solicitação de parceria para outro usuário")
    public ResponseEntity<ParceriaResponse> solicitar(
            @RequestBody @Valid SolicitarParceriaRequest request,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        ParceriaResponse response = parceriaService.solicitar(usuarioId, request.destinatarioId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/aceitar")
    @Operation(summary = "Aceitar solicitação de parceria")
    public ResponseEntity<ParceriaResponse> aceitar(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(parceriaService.aceitar(id, usuarioId));
    }

    @PostMapping("/{id}/recusar")
    @Operation(summary = "Recusar solicitação de parceria")
    public ResponseEntity<ParceriaResponse> recusar(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(parceriaService.recusar(id, usuarioId));
    }
}