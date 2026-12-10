package com.tools.payments.domain.enums;

import com.tools.payments.domain.exception.TipoPagamentoInvalidoException;

/**
 * Representa as formas de pagamento aceitas pela API.
 *
 * <p>Cada tipo carrega o valor textual utilizado no contrato JSON, que pode
 * conter espaços (por exemplo, {@code "PARCELADO LOJA"}). A conversão entre o
 * texto do contrato e o enum é feita pelo método {@link #fromValor(String)}.</p>
 *
 * @since 1.0.0
 */
public enum TipoPagamento {

    /** Pagamento à vista. */
    AVISTA("AVISTA"),

    /** Pagamento parcelado sem juros pela loja. */
    PARCELADO_LOJA("PARCELADO LOJA"),

    /** Pagamento parcelado com juros pelo emissor do cartão. */
    PARCELADO_EMISSOR("PARCELADO EMISSOR");

    private final String valor;

    TipoPagamento(final String valor) {
        this.valor = valor;
    }

    /**
     * Retorna o valor textual do tipo conforme o contrato JSON.
     *
     * @return valor textual do tipo de pagamento.
     */
    public String getValor() {
        return valor;
    }

    /**
     * Converte o texto recebido no contrato JSON para o enum correspondente.
     *
     * @param valor texto do tipo de pagamento, por exemplo {@code "AVISTA"}.
     * @return o tipo de pagamento correspondente.
     * @throws TipoPagamentoInvalidoException caso o valor seja nulo, vazio ou não mapeado.
     */
    public static TipoPagamento fromValor(final String valor) {
        if (valor == null || valor.isBlank()) {
            throw new TipoPagamentoInvalidoException(valor);
        }
        final String normalizado = valor.trim().toUpperCase();
        for (final TipoPagamento tipo : values()) {
            if (tipo.valor.equalsIgnoreCase(normalizado)) {
                return tipo;
            }
        }
        throw new TipoPagamentoInvalidoException(valor);
    }
}
