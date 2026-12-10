package com.tools.payments.application.command;

import com.tools.payments.domain.enums.TipoPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Comando de entrada para a criação de um pagamento.
 *
 * <p>Representa os dados já convertidos para os tipos de domínio, desacoplando
 * a camada de aplicação do formato de transporte (JSON/HTTP).</p>
 *
 * @param id             identificador único da transação.
 * @param cartao         número do cartão (mascarado).
 * @param valor          valor da transação.
 * @param dataHora       data e hora da transação.
 * @param estabelecimento nome do estabelecimento.
 * @param tipo           tipo de pagamento.
 * @param parcelas       quantidade de parcelas.
 * @since 1.0.0
 */
public record CriarPagamentoCommand(
        String id,
        String cartao,
        BigDecimal valor,
        LocalDateTime dataHora,
        String estabelecimento,
        TipoPagamento tipo,
        String parcelas) {
}
