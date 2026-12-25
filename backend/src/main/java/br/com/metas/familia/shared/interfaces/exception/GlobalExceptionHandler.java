package br.com.metas.familia.shared.interfaces.exception;

import br.com.metas.familia.goal.domain.exception.MetaInativaException;
import br.com.metas.familia.goal.domain.exception.MetaNaoEncontradaException;
import br.com.metas.familia.goal.domain.exception.ParcelaNaoEncontradaException;
import br.com.metas.familia.identity.domain.exception.UsuarioInativoException;
import br.com.metas.familia.identity.domain.exception.UsuarioJaExisteException;
import br.com.metas.familia.shared.domain.exception.DominioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ==========================================
    // IDENTITY
    // ==========================================
    @ExceptionHandler(UsuarioJaExisteException.class)
    public ResponseEntity<ErroResponse> handleUsuarioJaExiste(UsuarioJaExisteException ex) {
        log.warn("evento=REGRA_NEGOCIO status=409 motivo={}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErroResponse.of(HttpStatus.CONFLICT.value(), ex.getMessage()));
    }

    @ExceptionHandler(UsuarioInativoException.class)
    public ResponseEntity<ErroResponse> handleUsuarioInativo(UsuarioInativoException ex) {
        log.warn("evento=REGRA_NEGOCIO status=403 motivo={}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ErroResponse.of(HttpStatus.FORBIDDEN.value(), ex.getMessage()));
    }

    // ==========================================
    // GOAL
    // ==========================================
    @ExceptionHandler({MetaNaoEncontradaException.class, ParcelaNaoEncontradaException.class})
    public ResponseEntity<ErroResponse> handleRecursoNaoEncontrado(DominioException ex) {
        log.warn("evento=RECURSO_NAO_ENCONTRADO status=404 motivo={}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErroResponse.of(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
    }

    @ExceptionHandler(MetaInativaException.class)
    public ResponseEntity<ErroResponse> handleMetaInativa(MetaInativaException ex) {
        log.warn("evento=REGRA_NEGOCIO status=409 motivo={}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErroResponse.of(HttpStatus.CONFLICT.value(), ex.getMessage()));
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ErroResponse> handleConflitoConcorrencia(ObjectOptimisticLockingFailureException ex) {
        log.warn("evento=CONFLITO_CONCORRENCIA status=409 tipo={}", ex.getClass().getSimpleName());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErroResponse.of(
                        HttpStatus.CONFLICT.value(),
                        "Este registro acabou de ser atualizado por outra pessoa. A tela será sincronizada com os dados mais recentes."
                ));
    }

    // ==========================================
    // GENÉRICAS / VALIDAÇÃO
    // ==========================================
    @ExceptionHandler(DominioException.class)
    public ResponseEntity<ErroResponse> handleDominio(DominioException ex) {
        log.warn("evento=REGRA_NEGOCIO status=400 motivo={}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErroResponse.of(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> handleValidacao(MethodArgumentNotValidException ex) {
        Map<String, String> erros = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            erros.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        log.warn("evento=VALIDACAO_ENTRADA status=400 campos={}", erros.keySet());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErroResponse(
                        Instant.now(),
                        HttpStatus.BAD_REQUEST.value(),
                        "Dados inválidos.",
                        erros
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> handleErroInesperado(Exception ex) {
        log.error("evento=ERRO_INTERNO status=500 tipo={}", ex.getClass().getSimpleName());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErroResponse.of(
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "Erro interno no servidor."
                ));
    }

    public record ErroResponse(
            Instant timestamp,
            int status,
            String mensagem,
            Map<String, String> campos
    ) {
        public static ErroResponse of(int status, String mensagem) {
            return new ErroResponse(Instant.now(), status, mensagem, Map.of());
        }
    }
}