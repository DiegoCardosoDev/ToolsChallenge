package com.tools.payments.domain.exception;

/**
 * Exceção lançada quando se tenta estornar uma transação que não está autorizada.
 *
 * <p>Somente transações com status {@code AUTORIZADO} podem ser estornadas.</p>
 *
 * @since 1.0.0
 */
public class TransacaoNaoAutorizadaException extends DomainException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção para o identificador informado.
     *
     * @param id identificador da transação não autorizada.
     */
    public TransacaoNaoAutorizadaException(final String id) {
        super("Transação não autorizada não pode ser estornada. Id: " + id);
    }
}
