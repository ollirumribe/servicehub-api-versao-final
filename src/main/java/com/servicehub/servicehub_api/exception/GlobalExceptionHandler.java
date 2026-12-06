package com.servicehub.servicehub_api.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

/** Todos os erros da API saem no formato ProblemDetail (application/problem+json). */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 404 - recurso não existe
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(ResourceNotFoundException ex, HttpServletRequest req) {
        return problema(HttpStatus.NOT_FOUND, ProblemTypes.NOT_FOUND, "Recurso não encontrado", ex.getMessage(), req);
    }

    // 400 - Bean Validation (@Valid) falhou
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> campos.put(e.getField(), e.getDefaultMessage()));

        ResponseEntity<ProblemDetail> resposta = problema(HttpStatus.BAD_REQUEST, ProblemTypes.VALIDATION,
                "Dados inválidos", "Um ou mais campos não passaram na validação", req);
        resposta.getBody().setProperty("errors", campos);
        return resposta;
    }

    // 400 - JSON mal formatado ou valor inválido (ex.: role "XYZ", status "ABC")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleJsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return problema(HttpStatus.BAD_REQUEST, ProblemTypes.MALFORMED, "Requisição mal formada",
                "Corpo da requisição inválido ou mal formatado", req);
    }

    // 400 - parâmetro da URL com tipo errado (ex.: /services/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> handleTipoInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        return problema(HttpStatus.BAD_REQUEST, ProblemTypes.MALFORMED, "Requisição mal formada",
                "Parâmetro '" + ex.getName() + "' com valor inválido", req);
    }

    // 409 - transição de status proibida (ex.: COMPLETED -> PENDING)
    @ExceptionHandler(InvalidTransitionException.class)
    public ResponseEntity<ProblemDetail> handleTransicao(InvalidTransitionException ex, HttpServletRequest req) {
        return problema(HttpStatus.CONFLICT, ProblemTypes.INVALID_TRANSITION, "Transição de status inválida",
                ex.getMessage(), req);
    }

    // 409 - regra de negócio (e-mail duplicado, avaliar ordem não concluída, avaliação repetida)
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ProblemDetail> handleNegocio(BusinessException ex, HttpServletRequest req) {
        return problema(HttpStatus.CONFLICT, ProblemTypes.BUSINESS_RULE, "Regra de negócio violada",
                ex.getMessage(), req);
    }

    // 401 - login com e-mail ou senha errados
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ProblemDetail> handleLoginInvalido(BadCredentialsException ex, HttpServletRequest req) {
        return problema(HttpStatus.UNAUTHORIZED, ProblemTypes.UNAUTHORIZED, "Não autenticado",
                "E-mail ou senha inválidos", req);
    }

    // 403 - @PreAuthorize negou ou usuário tentou mexer em recurso de outra pessoa
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAcessoNegado(AccessDeniedException ex, HttpServletRequest req) {
        return problema(HttpStatus.FORBIDDEN, ProblemTypes.FORBIDDEN, "Acesso negado",
                "Você não tem permissão para esta operação", req);
    }

    // Demais erros do próprio Spring (rota inexistente 404, método não permitido 405, 415...):
    // mantém o status que o Spring escolheu. Qualquer outro erro vira 500, sem expor detalhes.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleInesperado(Exception ex, HttpServletRequest req) {
        if (ex instanceof ErrorResponse erroDoSpring) {
            HttpStatus status = HttpStatus.valueOf(erroDoSpring.getStatusCode().value());
            URI tipo = status == HttpStatus.NOT_FOUND ? ProblemTypes.NOT_FOUND : ProblemTypes.MALFORMED;
            return problema(status, tipo, status.getReasonPhrase(), erroDoSpring.getBody().getDetail(), req);
        }
        log.error("Erro inesperado em {} {}", req.getMethod(), req.getRequestURI(), ex);
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, ProblemTypes.INTERNAL, "Erro interno",
                "Ocorreu um erro inesperado", req);
    }

    private ResponseEntity<ProblemDetail> problema(HttpStatus status, URI type, String title,
                                                   String detail, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setType(type);
        pd.setTitle(title);
        pd.setInstance(URI.create(req.getRequestURI()));
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }
}
