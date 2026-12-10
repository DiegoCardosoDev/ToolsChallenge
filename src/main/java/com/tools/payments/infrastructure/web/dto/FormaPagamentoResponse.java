package com.tools.payments.infrastructure.web.dto;

/**
 * DTO com a forma de pagamento retornada pela API.
 *
 * @param tipo     tipo de pagamento conforme o contrato (ex.: {@code PARCELADO LOJA}).
 * @param parcelas quantidade de parcelas.
 * @since 1.0.0
 */
public record FormaPagamentoResponse(String tipo, String parcelas) {
}
