package com.tools.payments.support;

import com.tools.payments.domain.enums.StatusTransacao;
import com.tools.payments.domain.enums.TipoPagamento;
import com.tools.payments.domain.model.Descricao;
import com.tools.payments.domain.model.FormaPagamento;
import com.tools.payments.domain.model.Transacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Fábrica de transações para uso nos testes.
 *
 * @since 1.0.0
 */
public final class TransacaoFixture {

    private static final LocalDateTime DATA_HORA = LocalDateTime.of(2021, 5, 1, 18, 30);

    private TransacaoFixture() {
    }

    /**
     * Cria uma transação autorizada.
     *
     * @param id identificador da transação.
     * @return transação autorizada.
     */
    public static Transacao autorizada(final String id) {
        return nova(id, StatusTransacao.AUTORIZADO);
    }

    /**
     * Cria uma transação cancelada.
     *
     * @param id identificador da transação.
     * @return transação cancelada.
     */
    public static Transacao cancelada(final String id) {
        return nova(id, StatusTransacao.CANCELADO);
    }

    private static Transacao nova(final String id, final StatusTransacao status) {
        final Descricao descricao = new Descricao(
                new BigDecimal("500.50"), DATA_HORA, "PetShop Mundo cão",
                "1234567890", "147258369", status);
        final FormaPagamento formaPagamento = new FormaPagamento(TipoPagamento.AVISTA, "1");
        return new Transacao(id, "4444********1234", descricao, formaPagamento);
    }
}
