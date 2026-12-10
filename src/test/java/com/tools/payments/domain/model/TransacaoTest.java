package com.tools.payments.domain.model;

import com.tools.payments.domain.enums.StatusTransacao;
import com.tools.payments.domain.enums.TipoPagamento;
import com.tools.payments.domain.exception.DomainException;
import com.tools.payments.domain.exception.TransacaoJaCanceladaException;
import com.tools.payments.domain.exception.TransacaoNaoAutorizadaException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransacaoTest {

    private static final LocalDateTime DATA_HORA = LocalDateTime.of(2021, 5, 1, 18, 30);

    private Transacao transacaoComStatus(final StatusTransacao status) {
        final String nsu = status == StatusTransacao.NEGADO ? null : "1234567890";
        final String codigo = status == StatusTransacao.NEGADO ? null : "147258369";
        final Descricao descricao = new Descricao(
                new BigDecimal("500.50"), DATA_HORA, "PetShop", nsu, codigo, status);
        final FormaPagamento formaPagamento = new FormaPagamento(TipoPagamento.AVISTA, "1");
        return new Transacao("100023568900001", "4444********1234", descricao, formaPagamento);
    }

    @Test
    void deveEstornarTransacaoAutorizada() {
        final Transacao estornada = transacaoComStatus(StatusTransacao.AUTORIZADO).estornar();

        assertThat(estornada.getDescricao().getStatus()).isEqualTo(StatusTransacao.CANCELADO);
        assertThat(estornada.estaCancelada()).isTrue();
    }

    @Test
    void deveFalharAoEstornarTransacaoJaCancelada() {
        final Transacao transacao = transacaoComStatus(StatusTransacao.CANCELADO);

        assertThatThrownBy(transacao::estornar)
                .isInstanceOf(TransacaoJaCanceladaException.class);
    }

    @Test
    void deveFalharAoEstornarTransacaoNaoAutorizada() {
        final Transacao transacao = transacaoComStatus(StatusTransacao.NEGADO);

        assertThatThrownBy(transacao::estornar)
                .isInstanceOf(TransacaoNaoAutorizadaException.class);
    }

    @Test
    void deveRejeitarIdVazio() {
        final Descricao descricao = new Descricao(
                new BigDecimal("10.00"), DATA_HORA, "PetShop", "1234567890", "147258369",
                StatusTransacao.AUTORIZADO);

        assertThatThrownBy(() -> new Transacao(
                " ", "4444********1234", descricao, new FormaPagamento(TipoPagamento.AVISTA, "1")))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("id");
    }
}
