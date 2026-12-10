package com.tools.payments.domain.enums;

import com.tools.payments.domain.exception.TipoPagamentoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TipoPagamentoTest {

    @Test
    void deveConverterAvista() {
        assertThat(TipoPagamento.fromValor("AVISTA")).isEqualTo(TipoPagamento.AVISTA);
    }

    @Test
    void deveConverterParceladoLojaComEspaco() {
        assertThat(TipoPagamento.fromValor("PARCELADO LOJA")).isEqualTo(TipoPagamento.PARCELADO_LOJA);
    }

    @Test
    void deveConverterIgnorandoCaixaEEspacos() {
        assertThat(TipoPagamento.fromValor(" parcelado emissor "))
                .isEqualTo(TipoPagamento.PARCELADO_EMISSOR);
    }

    @Test
    void deveRejeitarValorInvalido() {
        assertThatThrownBy(() -> TipoPagamento.fromValor("PIX"))
                .isInstanceOf(TipoPagamentoInvalidoException.class);
    }

    @Test
    void deveRejeitarValorNulo() {
        assertThatThrownBy(() -> TipoPagamento.fromValor(null))
                .isInstanceOf(TipoPagamentoInvalidoException.class);
    }
}
