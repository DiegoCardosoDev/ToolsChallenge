package com.tools.payments.domain.enums;

/**
 * Representa os possíveis status de uma transação de pagamento.
 *
 * <p>Os valores {@link #AUTORIZADO} e {@link #NEGADO} são definidos no momento
 * da criação da transação. O valor {@link #CANCELADO} indica que a transação
 * foi estornada.</p>
 *
 * @since 1.0.0
 */
public enum StatusTransacao {

    /** Transação aprovada e autorizada pelo emissor. */
    AUTORIZADO,

    /** Transação recusada pelo emissor. */
    NEGADO,

    /** Transação estornada (cancelada) após ter sido autorizada. */
    CANCELADO
}
