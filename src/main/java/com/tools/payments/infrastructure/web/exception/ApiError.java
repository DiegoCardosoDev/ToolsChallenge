package com.tools.payments.infrastructure.web.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

/**
 * Modelo padronizado de resposta de erro da API.
 *
 * @param timestamp   instante em que o erro ocorreu.
 * @param status      código HTTP.
 * @param error       descrição curta do status HTTP.
 * @param message     mensagem detalhada do erro.
 * @param path        caminho da requisição que gerou o erro.
 * @param traceId     identificador de rastreabilidade da requisição.
 * @param campos      lista de erros por campo (presente em falhas de validação).
 * @since 1.0.0
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        String traceId,
        List<CampoErro> campos) {

    /**
     * Detalhe de erro de validação de um campo específico.
     *
     * @param campo    nome do campo inválido.
     * @param mensagem mensagem de validação.
     */
    public record CampoErro(String campo, String mensagem) {
    }
}
