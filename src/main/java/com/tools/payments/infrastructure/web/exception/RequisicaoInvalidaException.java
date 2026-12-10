package com.tools.payments.infrastructure.web.exception;

/**
 * Exceção lançada quando os dados recebidos na requisição não podem ser convertidos
 * para os tipos de domínio (ex.: valor ou data/hora em formato inválido).
 *
 * <p>É tratada pela camada web e convertida em resposta HTTP 400 (Bad Request).</p>
 *
 * @since 1.0.0
 */
public class RequisicaoInvalidaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com a mensagem informada.
     *
     * @param mensagem descrição do erro de conversão.
     */
    public RequisicaoInvalidaException(final String mensagem) {
        super(mensagem);
    }
}
