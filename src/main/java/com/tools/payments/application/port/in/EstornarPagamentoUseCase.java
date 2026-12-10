package com.tools.payments.application.port.in;

import com.tools.payments.domain.model.Transacao;

/**
 * Porta de entrada do caso de uso de estorno de pagamento.
 *
 * @since 1.0.0
 */
public interface EstornarPagamentoUseCase {

    /**
     * Executa o estorno de um pagamento.
     *
     * @param id identificador da transação a ser estornada.
     * @return a transação com status cancelado.
     */
    Transacao executar(String id);
}
