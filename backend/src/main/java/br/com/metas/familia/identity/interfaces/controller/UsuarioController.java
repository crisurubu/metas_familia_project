package br.com.metas.familia.identity.interfaces.controller;

import br.com.metas.familia.identity.application.port.ConsultarUsuarioPort;
import br.com.metas.familia.identity.application.port.dto.UsuarioPublicoDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuários", description = "Busca de usuários para compartilhamento de metas")
public class UsuarioController {

    private final ConsultarUsuarioPort consultarUsuarioPort;

    public UsuarioController(ConsultarUsuarioPort consultarUsuarioPort) {
        this.consultarUsuarioPort = consultarUsuarioPort;
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar usuários ativos por nome, username, e-mail ou telefone")
    public ResponseEntity<List<UsuarioPublicoDto>> buscar(@RequestParam("termo") String termo) {
        return ResponseEntity.ok(consultarUsuarioPort.buscarPorTermo(termo));
    }
}