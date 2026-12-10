package com.tools.payments.domain.model;

import com.tools.payments.domain.enums.StatusTransacao;
import com.tools.payments.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DescricaoTest {

    private static final LocalDateTime DATA_HORA = LocalDateTime.of(2021, 5, 1, 18, 30);

    @Test
    void deveCriarDescricaoAutorizadaValida() {
        final Descricao descricao = new Descricao(
                new BigDecimal("500.50"), DATA_HORA, "PetShop", "1234567890", "147258369",
                StatusTransacao.AUTORIZADO);

        assertThat(descricao.getStatus()).isEqualTo(StatusTransacao.AUTORIZADO);
        assertThat(descricao.getNsu()).isEqualTo("1234567890");
    }

    @Test
    void deveRejeitarValorMenorOuIgualAZero() {
        assertThatThrownBy(() -> new Descricao(
                BigDecimal.ZERO, DATA_HORA, "PetShop", "1234567890", "147258369",
                StatusTransacao.AUTORIZADO))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("valor");
    }

    @Test
    void deveRejeitarAutorizadaSemNsuOuCodigo() {
        assertThatThrownBy(() -> new Descricao(
                new BigDecimal("10.00"), DATA_HORA, "PetShop", null, null,
                StatusTransacao.AUTORIZADO))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("NSU");
    }

    @Test
    void devePermitirNegadaSemNsuECodigo() {
        final Descricao descricao = new Descricao(
                new BigDecimal("10.00"), DATA_HORA, "PetShop", null, null,
                StatusTransacao.NEGADO);

        assertThat(descricao.getStatus()).isEqualTo(StatusTransacao.NEGADO);
    }

    @Test
    void cancelarDeveRetornarNovaInstanciaCancelada() {
        final Descricao descricao = new Descricao(
                new BigDecimal("10.00"), DATA_HORA, "PetShop", "1234567890", "147258369",
                StatusTransacao.AUTORIZADO);

        final Descricao cancelada = descricao.cancelar();

        assertThat(cancelada.getStatus()).isEqualTo(StatusTransacao.CANCELADO);
        assertThat(descricao.getStatus()).isEqualTo(StatusTransacao.AUTORIZADO);
    }
}
