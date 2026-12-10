package com.tools.payments.domain.exception;

/**
 * Exceção base para todos os erros de regra de negócio do domínio de pagamentos.
 *
 * <p>Estende {@link RuntimeException} para não poluir as assinaturas das camadas
 * superiores e é tratada de forma centralizada pelo {@code GlobalExceptionHandler}.</p>
 *
 * @since 1.0.0
 */
public class DomainException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com a mensagem informada.
     *
     * @param mensagem descrição do erro de domínio.
     */
    public DomainException(final String mensagem) {
        super(mensagem);
    }
}
