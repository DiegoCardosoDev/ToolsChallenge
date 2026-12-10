package com.tools.payments.domain.model;

import com.tools.payments.domain.enums.StatusTransacao;
import com.tools.payments.domain.exception.DomainException;
import com.tools.payments.domain.exception.TransacaoJaCanceladaException;
import com.tools.payments.domain.exception.TransacaoNaoAutorizadaException;

import java.util.Objects;

/**
 * Raiz de agregado que representa uma transação de pagamento.
 *
 * <p>É imutável: operações que alteram o estado (como o estorno) retornam uma
 * nova instância, preservando a consistência do modelo de domínio.</p>
 *
 * @since 1.0.0
 */
public final class Transacao {

    private final String id;
    private final String cartao;
    private final Descricao descricao;
    private final FormaPagamento formaPagamento;

    /**
     * Cria uma transação de pagamento.
     *
     * @param id             identificador único da transação; obrigatório.
     * @param cartao         número do cartão (mascarado); obrigatório.
     * @param descricao      detalhes da transação; obrigatórios.
     * @param formaPagamento forma de pagamento; obrigatória.
     * @throws DomainException caso algum campo obrigatório esteja ausente.
     */
    public Transacao(final String id,
                     final String cartao,
                     final Descricao descricao,
                     final FormaPagamento formaPagamento) {
        if (id == null || id.isBlank()) {
            throw new DomainException("O id da transação é obrigatório.");
        }
        if (cartao == null || cartao.isBlank()) {
            throw new DomainException("O cartão é obrigatório.");
        }
        if (descricao == null) {
            throw new DomainException("A descrição da transação é obrigatória.");
        }
        if (formaPagamento == null) {
            throw new DomainException("A forma de pagamento é obrigatória.");
        }
        this.id = id;
        this.cartao = cartao;
        this.descricao = descricao;
        this.formaPagamento = formaPagamento;
    }

    /**
     * Realiza o estorno da transação, retornando uma nova instância cancelada.
     *
     * <p>Somente transações com status {@link StatusTransacao#AUTORIZADO} podem
     * ser estornadas.</p>
     *
     * @return nova transação com status {@link StatusTransacao#CANCELADO}.
     * @throws TransacaoJaCanceladaException caso a transação já esteja cancelada.
     * @throws TransacaoNaoAutorizadaException caso a transação não esteja autorizada.
     */
    public Transacao estornar() {
        final StatusTransacao statusAtual = descricao.getStatus();
        if (statusAtual == StatusTransacao.CANCELADO) {
            throw new TransacaoJaCanceladaException(id);
        }
        if (statusAtual != StatusTransacao.AUTORIZADO) {
            throw new TransacaoNaoAutorizadaException(id);
        }
        return new Transacao(id, cartao, descricao.cancelar(), formaPagamento);
    }

    /**
     * Indica se a transação está autorizada.
     *
     * @return {@code true} se o status for {@link StatusTransacao#AUTORIZADO}.
     */
    public boolean estaAutorizada() {
        return descricao.getStatus() == StatusTransacao.AUTORIZADO;
    }

    /**
     * Indica se a transação está cancelada.
     *
     * @return {@code true} se o status for {@link StatusTransacao#CANCELADO}.
     */
    public boolean estaCancelada() {
        return descricao.getStatus() == StatusTransacao.CANCELADO;
    }

    /**
     * Retorna o identificador único da transação.
     *
     * @return id da transação.
     */
    public String getId() {
        return id;
    }

    /**
     * Retorna o número do cartão (mascarado).
     *
     * @return cartão da transação.
     */
    public String getCartao() {
        return cartao;
    }

    /**
     * Retorna os detalhes da transação.
     *
     * @return descrição da transação.
     */
    public Descricao getDescricao() {
        return descricao;
    }

    /**
     * Retorna a forma de pagamento.
     *
     * @return forma de pagamento da transação.
     */
    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Transacao transacao)) {
            return false;
        }
        return Objects.equals(id, transacao.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
