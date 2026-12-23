package br.com.metas.familia.identity.interfaces.controller;

import br.com.metas.familia.identity.application.port.ConsultarUsuarioPort;
import br.com.metas.familia.identity.application.port.dto.UsuarioPublicoDto;
import br.com.metas.familia.identity.application.service.AutenticarUsuarioService;
import br.com.metas.familia.identity.application.service.CadastrarUsuarioService;
import br.com.metas.familia.identity.interfaces.dto.CadastroUsuarioRequest;
import br.com.metas.familia.identity.interfaces.dto.LoginRequest;
import br.com.metas.familia.shared.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Cadastro, login, logout e dados do usuário logado")
public class AuthController {

    private final CadastrarUsuarioService cadastrarUsuarioService;
    private final AutenticarUsuarioService autenticarUsuarioService;
    private final ConsultarUsuarioPort consultarUsuarioPort;
    private final JwtService jwtService;
    private final String cookieName;
    private final boolean cookieSecure;
    private final String cookieSameSite;

    public AuthController(
            CadastrarUsuarioService cadastrarUsuarioService,
            AutenticarUsuarioService autenticarUsuarioService,
            ConsultarUsuarioPort consultarUsuarioPort,
            JwtService jwtService,
            @Value("${app.jwt.cookie-name:metas_token}") String cookieName,
            @Value("${app.jwt.cookie-secure:false}") boolean cookieSecure,
            @Value("${app.jwt.cookie-same-site:Lax}") String cookieSameSite
    ) {
        this.cadastrarUsuarioService = cadastrarUsuarioService;
        this.autenticarUsuarioService = autenticarUsuarioService;
        this.consultarUsuarioPort = consultarUsuarioPort;
        this.jwtService = jwtService;
        this.cookieName = cookieName;
        this.cookieSecure = cookieSecure;
        this.cookieSameSite = cookieSameSite;
    }

    @PostMapping("/cadastro")
    @Operation(summary = "Cadastrar novo usuário")
    public ResponseEntity<UsuarioPublicoDto> cadastrar(@RequestBody @Valid CadastroUsuarioRequest request) {
        UsuarioPublicoDto usuario = cadastrarUsuarioService.executar(
                request.nome(),
                request.username(),
                request.email(),
                request.telefone(),
                request.senha()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuário e gravar JWT em cookie HttpOnly")
    public ResponseEntity<UsuarioPublicoDto> login(
            @RequestBody @Valid LoginRequest request,
            HttpServletResponse response
    ) {
        UsuarioPublicoDto usuario = autenticarUsuarioService.executar(
                request.identificador(),
                request.senha()
        );

        String token = jwtService.gerarToken(usuario.id(), usuario.username());

        ResponseCookie cookie = ResponseCookie.from(cookieName, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(jwtService.getExpiracaoSegundos())
                .sameSite(cookieSameSite)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return ResponseEntity.ok(usuario);
    }

    @PostMapping("/logout")
    @Operation(summary = "Encerrar sessão removendo o cookie HttpOnly")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0)
                .sameSite(cookieSameSite)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    @Operation(summary = "Retornar dados do usuário autenticado")
    public ResponseEntity<UsuarioPublicoDto> me(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UUID usuarioId)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return consultarUsuarioPort.buscarPorId(usuarioId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }
}