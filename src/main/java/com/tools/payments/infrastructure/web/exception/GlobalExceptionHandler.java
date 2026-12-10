package com.tools.payments.infrastructure.web.exception;

import com.tools.payments.domain.exception.DomainException;
import com.tools.payments.domain.exception.ParcelasInvalidasException;
import com.tools.payments.domain.exception.TipoPagamentoInvalidoException;
import com.tools.payments.domain.exception.TransacaoJaCanceladaException;
import com.tools.payments.domain.exception.TransacaoJaExistenteException;
import com.tools.payments.domain.exception.TransacaoNaoAutorizadaException;
import com.tools.payments.domain.exception.TransacaoNaoEncontradaException;
import com.tools.payments.infrastructure.web.filter.TraceIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.List;

/**
 * Tratamento centralizado de exceções da API.
 *
 * <p>Converte as exceções de domínio, de validação e de infraestrutura em respostas
 * HTTP padronizadas ({@link ApiError}), com o {@code traceId} corrente para
 * rastreabilidade.</p>
 *
 * @since 1.0.0
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Trata transação não encontrada (HTTP 404).
     *
     * @param ex      exceção lançada.
     * @param request requisição corrente.
     * @return resposta padronizada de erro.
     */
    @ExceptionHandler(TransacaoNaoEncontradaException.class)
    public ResponseEntity<ApiError> handleNaoEncontrada(final TransacaoNaoEncontradaException ex,
                                                        final HttpServletRequest request) {
        LOG.warn("Transação não encontrada. id={}", ex.getId());
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, List.of());
    }

    /**
     * Trata conflito de estado: transação já existente ou já cancelada (HTTP 409).
     *
     * @param ex      exceção lançada.
     * @param request requisição corrente.
     * @return resposta padronizada de erro.
     */
    @ExceptionHandler({TransacaoJaExistenteException.class, TransacaoJaCanceladaException.class})
    public ResponseEntity<ApiError> handleConflito(final DomainException ex,
                                                   final HttpServletRequest request) {
        LOG.warn("Conflito de estado na transação: {}", ex.getMessage());
        return build(HttpStatus.CONFLICT, ex.getMessage(), request, List.of());
    }

    /**
     * Trata erros de regra de negócio não mapeáveis a outro status (HTTP 422).
     *
     * @param ex      exceção lançada.
     * @param request requisição corrente.
     * @return resposta padronizada de erro.
     */
    @ExceptionHandler({TransacaoNaoAutorizadaException.class,
            TipoPagamentoInvalidoException.class,
            ParcelasInvalidasException.class,
            DomainException.class})
    public ResponseEntity<ApiError> handleRegraNegocio(final DomainException ex,
                                                       final HttpServletRequest request) {
        LOG.warn("Violação de regra de negócio: {}", ex.getMessage());
        return build(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), request, List.of());
    }

    /**
     * Trata dados de requisição não conversíveis (HTTP 400).
     *
     * @param ex      exceção lançada.
     * @param request requisição corrente.
     * @return resposta padronizada de erro.
     */
    @ExceptionHandler(RequisicaoInvalidaException.class)
    public ResponseEntity<ApiError> handleRequisicaoInvalida(final RequisicaoInvalidaException ex,
                                                             final HttpServletRequest request) {
        LOG.warn("Requisição inválida: {}", ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request, List.of());
    }

    /**
     * Trata falhas de validação de campos (HTTP 400).
     *
     * @param ex      exceção lançada.
     * @param request requisição corrente.
     * @return resposta padronizada de erro com a lista de campos inválidos.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidacao(final MethodArgumentNotValidException ex,
                                                    final HttpServletRequest request) {
        final List<ApiError.CampoErro> campos = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> new ApiError.CampoErro(erro.getField(), erro.getDefaultMessage()))
                .toList();
        LOG.warn("Falha de validação de campos. total={}", campos.size());
        return build(HttpStatus.BAD_REQUEST, "Erro de validação de dados.", request, campos);
    }

    /**
     * Trata corpo de requisição inválido ou malformado (HTTP 400).
     *
     * @param ex      exceção lançada.
     * @param request requisição corrente.
     * @return resposta padronizada de erro.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleCorpoInvalido(final HttpMessageNotReadableException ex,
                                                        final HttpServletRequest request) {
        LOG.warn("Corpo de requisição inválido ou malformado.");
        return build(HttpStatus.BAD_REQUEST, "Corpo da requisição inválido ou malformado.", request, List.of());
    }

    /**
     * Trata recurso não encontrado (HTTP 404).
     *
     * @param ex      exceção lançada.
     * @param request requisição corrente.
     * @return resposta padronizada de erro.
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> handleRecursoNaoEncontrado(final NoResourceFoundException ex,
                                                               final HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "Recurso não encontrado.", request, List.of());
    }

    /**
     * Trata método HTTP não suportado (HTTP 405).
     *
     * @param ex      exceção lançada.
     * @param request requisição corrente.
     * @return resposta padronizada de erro.
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMetodoNaoSuportado(final HttpRequestMethodNotSupportedException ex,
                                                             final HttpServletRequest request) {
        LOG.warn("Método HTTP não suportado: {}", ex.getMethod());
        return build(HttpStatus.METHOD_NOT_ALLOWED, "Método HTTP não suportado.", request, List.of());
    }

    /**
     * Trata tipo de conteúdo (Content-Type) não suportado (HTTP 415).
     *
     * @param ex      exceção lançada.
     * @param request requisição corrente.
     * @return resposta padronizada de erro.
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> handleMediaTypeNaoSuportado(final HttpMediaTypeNotSupportedException ex,
                                                                final HttpServletRequest request) {
        LOG.warn("Tipo de conteúdo não suportado: {}", ex.getContentType());
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Tipo de conteúdo não suportado. Use application/json.", request, List.of());
    }

    /**
     * Trata erros inesperados (HTTP 500), sem expor detalhes internos.
     *
     * @param ex      exceção lançada.
     * @param request requisição corrente.
     * @return resposta padronizada de erro.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleInesperado(final Exception ex,
                                                     final HttpServletRequest request) {
        LOG.error("Erro interno inesperado.", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno inesperado.", request, List.of());
    }

    /**
     * Monta a resposta padronizada de erro.
     *
     * @param status  status HTTP.
     * @param mensagem mensagem de erro.
     * @param request requisição corrente.
     * @param campos  erros de validação por campo.
     * @return resposta HTTP com o {@link ApiError}.
     */
    private ResponseEntity<ApiError> build(final HttpStatus status,
                                           final String mensagem,
                                           final HttpServletRequest request,
                                           final List<ApiError.CampoErro> campos) {
        final ApiError erro = new ApiError(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                request.getRequestURI(),
                MDC.get(TraceIdFilter.TRACE_ID),
                campos);
        return ResponseEntity.status(status).body(erro);
    }
}
