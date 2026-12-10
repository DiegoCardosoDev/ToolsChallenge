package com.tools.payments.domain.exception;

/**
 * Exceção lançada quando uma transação não é encontrada pelo identificador informado.
 *
 * @since 1.0.0
 */
public class TransacaoNaoEncontradaException extends DomainException {

    private static final long serialVersionUID = 1L;

    private final String id;

    /**
     * Cria a exceção para o identificador informado.
     *
     * @param id identificador da transação não encontrada.
     */
    public TransacaoNaoEncontradaException(final String id) {
        super("Transação não encontrada para o id: " + id);
        this.id = id;
    }

    /**
     * Retorna o identificador da transação não encontrada.
     *
     * @return identificador informado na consulta.
     */
    public String getId() {
        return id;
    }
}
