package com.tools.payments.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO com a forma de pagamento recebida na requisição de pagamento.
 *
 * @param tipo     tipo de pagamento ({@code AVISTA}, {@code PARCELADO LOJA},
 *                 {@code PARCELADO EMISSOR}).
 * @param parcelas quantidade de parcelas como texto inteiro positivo.
 * @since 1.0.0
 */
public record FormaPagamentoRequest(

        @NotBlank(message = "O tipo de pagamento é obrigatório.")
        String tipo,

        @NotBlank(message = "A quantidade de parcelas é obrigatória.")
        @Pattern(regexp = "^[1-9]\\d*$",
                message = "A quantidade de parcelas deve ser um inteiro maior que zero.")
        String parcelas) {
}
