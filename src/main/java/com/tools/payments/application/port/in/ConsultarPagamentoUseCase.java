package com.tools.payments.application.port.in;

import com.tools.payments.domain.model.Transacao;

import java.util.List;

/**
 * Porta de entrada do caso de uso de consulta de pagamentos.
 *
 * @since 1.0.0
 */
public interface ConsultarPagamentoUseCase {

    /**
     * Busca uma transação pelo identificador.
     *
     * @param id identificador da transação.
     * @return a transação encontrada.
     */
    Transacao buscarPorId(String id);

    /**
     * Lista todas as transações.
     *
     * @return lista de transações; vazia caso não exista nenhuma.
     */
    List<Transacao> listarTodas();
}
