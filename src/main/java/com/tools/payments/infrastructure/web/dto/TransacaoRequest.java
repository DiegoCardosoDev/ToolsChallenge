package com.tools.payments.infrastructure.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * DTO com os dados da transação recebidos na requisição de pagamento.
 *
 * @param cartao         número do cartão mascarado (ex.: {@code 4444********1234}).
 * @param id             identificador único da transação (somente dígitos).
 * @param descricao      detalhes da transação.
 * @param formaPagamento forma de pagamento.
 * @since 1.0.0
 */
public record TransacaoRequest(

        @NotBlank(message = "O cartão é obrigatório.")
        @Pattern(regexp = "^\\d{4}\\*{8}\\d{4}$",
                message = "O cartão deve seguir o formato 4444********1234.")
        String cartao,

        @NotBlank(message = "O id é obrigatório.")
        @Pattern(regexp = "^\\d+$", message = "O id deve conter apenas dígitos.")
        String id,

        @NotNull(message = "A descrição é obrigatória.")
        @Valid
        DescricaoRequest descricao,

        @NotNull(message = "A forma de pagamento é obrigatória.")
        @Valid
        FormaPagamentoRequest formaPagamento) {
}
