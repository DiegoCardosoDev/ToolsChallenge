package com.tools.payments.domain.exception;

/**
 * Exceção lançada quando já existe uma transação com o identificador informado.
 *
 * <p>O identificador da transação deve ser único.</p>
 *
 * @since 1.0.0
 */
public class TransacaoJaExistenteException extends DomainException {

    private static final long serialVersionUID = 1L;

    private final String id;

    /**
     * Cria a exceção para o identificador informado.
     *
     * @param id identificador já existente.
     */
    public TransacaoJaExistenteException(final String id) {
        super("Já existe uma transação para o id: " + id);
        this.id = id;
    }

    /**
     * Retorna o identificador já existente.
     *
     * @return identificador informado.
     */
    public String getId() {
        return id;
    }
}
