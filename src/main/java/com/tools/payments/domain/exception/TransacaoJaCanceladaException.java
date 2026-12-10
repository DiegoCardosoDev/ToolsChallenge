package com.tools.payments.domain.exception;

/**
 * Exceção lançada quando se tenta estornar uma transação que já foi cancelada.
 *
 * @since 1.0.0
 */
public class TransacaoJaCanceladaException extends DomainException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção para o identificador informado.
     *
     * @param id identificador da transação já cancelada.
     */
    public TransacaoJaCanceladaException(final String id) {
        super("Transação já cancelada para o id: " + id);
    }
}
