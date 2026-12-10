package com.tools.payments.infrastructure.web.dto;

/**
 * DTO com os detalhes da transação retornados pela API.
 *
 * @param valor             valor formatado com duas casas decimais.
 * @param dataHora          data e hora no formato {@code dd/MM/yyyy HH:mm:ss}.
 * @param estabelecimento   nome do estabelecimento.
 * @param nsu               número sequencial único.
 * @param codigoAutorizacao código de autorização.
 * @param status            status da transação.
 * @since 1.0.0
 */
public record DescricaoResponse(
        String valor,
        String dataHora,
        String estabelecimento,
        String nsu,
        String codigoAutorizacao,
        String status) {
}
