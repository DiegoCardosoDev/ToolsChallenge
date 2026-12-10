package com.tools.payments.application.port.in;

import com.tools.payments.application.command.CriarPagamentoCommand;
import com.tools.payments.domain.model.Transacao;

/**
 * Porta de entrada do caso de uso de criação de pagamento.
 *
 * <p>Define o contrato consumido pela camada web, mantendo a dependência
 * apontada para a abstração e não para a implementação.</p>
 *
 * @since 1.0.0
 */
public interface CriarPagamentoUseCase {

    /**
     * Executa a criação de um pagamento.
     *
     * @param command dados do pagamento a ser criado.
     * @return a transação criada e autorizada.
     */
    Transacao executar(CriarPagamentoCommand command);
}
