package com.tools.payments.domain.model;

import com.tools.payments.domain.enums.TipoPagamento;
import com.tools.payments.domain.exception.DomainException;
import com.tools.payments.domain.exception.ParcelasInvalidasException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FormaPagamentoTest {

    @Test
    void deveNormalizarParcelasValidas() {
        final FormaPagamento formaPagamento = new FormaPagamento(TipoPagamento.PARCELADO_LOJA, " 3 ");

        assertThat(formaPagamento.getParcelas()).isEqualTo("3");
        assertThat(formaPagamento.getTipo()).isEqualTo(TipoPagamento.PARCELADO_LOJA);
    }

    @Test
    void deveRejeitarParcelasZero() {
        assertThatThrownBy(() -> new FormaPagamento(TipoPagamento.AVISTA, "0"))
                .isInstanceOf(ParcelasInvalidasException.class);
    }

    @Test
    void deveRejeitarParcelasNaoNumericas() {
        assertThatThrownBy(() -> new FormaPagamento(TipoPagamento.AVISTA, "abc"))
                .isInstanceOf(ParcelasInvalidasException.class);
    }

    @Test
    void deveRejeitarTipoNulo() {
        assertThatThrownBy(() -> new FormaPagamento(null, "1"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("tipo");
    }
}
