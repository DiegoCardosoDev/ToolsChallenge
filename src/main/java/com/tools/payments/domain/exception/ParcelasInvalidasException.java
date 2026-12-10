package com.tools.payments.domain.exception;

/**
 * Exceção lançada quando a quantidade de parcelas informada é inválida.
 *
 * <p>A quantidade de parcelas deve ser um número inteiro maior que zero.</p>
 *
 * @since 1.0.0
 */
public class ParcelasInvalidasException extends DomainException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção para o valor informado.
     *
     * @param parcelas valor de parcelas inválido.
     */
    public ParcelasInvalidasException(final String parcelas) {
        super("Quantidade de parcelas inválida: " + parcelas);
    }
}
