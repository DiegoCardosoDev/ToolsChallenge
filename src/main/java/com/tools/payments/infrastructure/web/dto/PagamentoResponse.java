package com.tools.payments.infrastructure.web.dto;

/**
 * DTO de resposta de pagamento/estorno.
 *
 * <p>Reflete o envelope {@code transacao} do contrato JSON de retorno.</p>
 *
 * @param transacao dados da transação.
 * @since 1.0.0
 */
public record PagamentoResponse(TransacaoResponse transacao) {
}
