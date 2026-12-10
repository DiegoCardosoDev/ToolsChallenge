package com.tools.payments.domain.exception;

/**
 * Exceção lançada quando o tipo de pagamento informado não é reconhecido.
 *
 * @since 1.0.0
 */
public class TipoPagamentoInvalidoException extends DomainException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção para o valor informado.
     *
     * @param valor valor de tipo de pagamento inválido.
     */
    public TipoPagamentoInvalidoException(final String valor) {
        super("Tipo de pagamento inválido: " + valor);
    }
}
