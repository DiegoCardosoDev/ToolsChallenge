package com.tools.payments.domain.model;

import com.tools.payments.domain.enums.TipoPagamento;
import com.tools.payments.domain.exception.DomainException;
import com.tools.payments.domain.exception.ParcelasInvalidasException;

import java.util.Objects;

/**
 * Representa a forma de pagamento de uma transação.
 *
 * <p>É um objeto de valor imutável composto pelo tipo de pagamento e pela
 * quantidade de parcelas.</p>
 *
 * @since 1.0.0
 */
public final class FormaPagamento {

    private final TipoPagamento tipo;
    private final String parcelas;

    /**
     * Cria uma forma de pagamento.
     *
     * @param tipo     tipo de pagamento; não pode ser nulo.
     * @param parcelas quantidade de parcelas; deve ser um inteiro maior que zero.
     * @throws DomainException             caso o tipo esteja ausente.
     * @throws ParcelasInvalidasException caso as parcelas não sejam um inteiro positivo.
     */
    public FormaPagamento(final TipoPagamento tipo, final String parcelas) {
        if (tipo == null) {
            throw new DomainException("O tipo de pagamento é obrigatório.");
        }
        if (parcelas == null || parcelas.isBlank()) {
            throw new DomainException("A quantidade de parcelas é obrigatória.");
        }
        final String parcelasNormalizadas = parcelas.trim();
        if (!isInteiroPositivo(parcelasNormalizadas)) {
            throw new ParcelasInvalidasException(parcelas);
        }
        this.tipo = tipo;
        this.parcelas = parcelasNormalizadas;
    }

    /**
     * Verifica se o texto informado representa um número inteiro maior que zero.
     *
     * @param valor texto a ser verificado.
     * @return {@code true} se for um inteiro positivo.
     */
    private static boolean isInteiroPositivo(final String valor) {
        try {
            return Integer.parseInt(valor) > 0;
        } catch (final NumberFormatException ex) {
            return false;
        }
    }

    /**
     * Retorna o tipo de pagamento.
     *
     * @return tipo de pagamento.
     */
    public TipoPagamento getTipo() {
        return tipo;
    }

    /**
     * Retorna a quantidade de parcelas.
     *
     * @return quantidade de parcelas.
     */
    public String getParcelas() {
        return parcelas;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FormaPagamento that)) {
            return false;
        }
        return tipo == that.tipo && Objects.equals(parcelas, that.parcelas);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tipo, parcelas);
    }
}
