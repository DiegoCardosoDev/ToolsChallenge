package com.tools.payments.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO com os detalhes da transação recebidos na requisição de pagamento.
 *
 * @param valor          valor da transação como texto decimal (ex.: {@code 500.50}).
 * @param dataHora       data e hora no formato {@code dd/MM/yyyy HH:mm:ss}.
 * @param estabelecimento nome do estabelecimento.
 * @since 1.0.0
 */
public record DescricaoRequest(

        @NotBlank(message = "O valor é obrigatório.")
        @Pattern(regexp = "^\\d+(\\.\\d{1,2})?$",
                message = "O valor deve ser um número decimal positivo (ex.: 500.50).")
        String valor,

        @NotBlank(message = "A data e hora é obrigatória.")
        @Pattern(regexp = "^\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}:\\d{2}$",
                message = "A data e hora deve seguir o formato dd/MM/yyyy HH:mm:ss.")
        String dataHora,

        @NotBlank(message = "O estabelecimento é obrigatório.")
        String estabelecimento) {
}
