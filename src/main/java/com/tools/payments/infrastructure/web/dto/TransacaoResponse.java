package com.tools.payments.infrastructure.web.dto;

/**
 * DTO com os dados da transação retornados pela API.
 *
 * @param cartao         número do cartão mascarado.
 * @param id             identificador único da transação.
 * @param descricao      detalhes da transação.
 * @param formaPagamento forma de pagamento.
 * @since 1.0.0
 */
public record TransacaoResponse(
        String cartao,
        String id,
        DescricaoResponse descricao,
        FormaPagamentoResponse formaPagamento) {
}
