package com.tools.payments.infrastructure.web.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Filtro responsável por propagar um identificador de rastreabilidade (traceId)
 * em todas as requisições.
 *
 * <p>Reaproveita o cabeçalho {@link #TRACE_ID_HEADER} quando enviado pelo cliente
 * ou gera um novo {@link UUID}. O valor é disponibilizado no {@link MDC} para os
 * logs e devolvido no cabeçalho de resposta.</p>
 *
 * @since 1.0.0
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

    /** Chave utilizada no MDC. */
    public static final String TRACE_ID = "traceId";

    /** Cabeçalho HTTP utilizado para transportar o traceId. */
    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    /**
     * Executa o filtro, adicionando o traceId ao MDC e ao cabeçalho de resposta.
     *
     * @param request  requisição HTTP.
     * @param response resposta HTTP.
     * @param filterChain cadeia de filtros.
     * @throws ServletException em caso de falha no processamento.
     * @throws IOException      em caso de erro de I/O.
     */
    @Override
    protected void doFilterInternal(final HttpServletRequest request,
                                    final HttpServletResponse response,
                                    final FilterChain filterChain) throws ServletException, IOException {
        final String traceId = resolveTraceId(request);
        MDC.put(TRACE_ID, traceId);
        response.setHeader(TRACE_ID_HEADER, traceId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(TRACE_ID);
        }
    }

    /**
     * Resolve o traceId a partir do cabeçalho ou gera um novo.
     *
     * @param request requisição HTTP.
     * @return traceId a ser utilizado.
     */
    private String resolveTraceId(final HttpServletRequest request) {
        final String header = request.getHeader(TRACE_ID_HEADER);
        if (header != null && !header.isBlank()) {
            return header;
        }
        return UUID.randomUUID().toString();
    }
}
