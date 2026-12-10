package com.tools.payments.infrastructure.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de requisição para criação de pagamento.
 *
 * <p>Reflete o envelope {@code transacao} do contrato JSON.</p>
 *
 * @param transacao dados da transação a ser criada.
 * @since 1.0.0
 */
public record PagamentoRequest(

        @NotNull(message = "O objeto transacao é obrigatório.")
        @Valid
        TransacaoRequest transacao) {
}
