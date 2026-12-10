package com.tools.payments.domain.model;

import com.tools.payments.domain.enums.StatusTransacao;
import com.tools.payments.domain.exception.DomainException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Representa os detalhes de uma transação de pagamento.
 *
 * <p>É um objeto de valor imutável que reúne valor, data/hora, estabelecimento,
 * NSU, código de autorização e status da transação.</p>
 *
 * @since 1.0.0
 */
public final class Descricao {

    private final BigDecimal valor;
    private final LocalDateTime dataHora;
    private final String estabelecimento;
    private final String nsu;
    private final String codigoAutorizacao;
    private final StatusTransacao status;

    /**
     * Cria a descrição de uma transação.
     *
     * @param valor            valor da transação; deve ser positivo.
     * @param dataHora         data e hora da transação; obrigatória.
     * @param estabelecimento  nome do estabelecimento; obrigatório.
     * @param nsu              número sequencial único; obrigatório para transações
     *                         autorizadas ou canceladas.
     * @param codigoAutorizacao código de autorização; obrigatório para transações
     *                         autorizadas ou canceladas.
     * @param status           status da transação; obrigatório.
     * @throws DomainException caso algum campo obrigatório esteja ausente ou inválido.
     */
    public Descricao(final BigDecimal valor,
                     final LocalDateTime dataHora,
                     final String estabelecimento,
                     final String nsu,
                     final String codigoAutorizacao,
                     final StatusTransacao status) {
        if (valor == null || valor.signum() <= 0) {
            throw new DomainException("O valor da transação deve ser maior que zero.");
        }
        if (dataHora == null) {
            throw new DomainException("A data e hora da transação é obrigatória.");
        }
        if (estabelecimento == null || estabelecimento.isBlank()) {
            throw new DomainException("O estabelecimento é obrigatório.");
        }
        if (status == null) {
            throw new DomainException("O status da transação é obrigatório.");
        }
        if (status != StatusTransacao.NEGADO
                && (nsu == null || nsu.isBlank() || codigoAutorizacao == null || codigoAutorizacao.isBlank())) {
            throw new DomainException("NSU e código de autorização são obrigatórios para transações autorizadas.");
        }
        this.valor = valor;
        this.dataHora = dataHora;
        this.estabelecimento = estabelecimento;
        this.nsu = nsu;
        this.codigoAutorizacao = codigoAutorizacao;
        this.status = status;
    }

    /**
     * Retorna uma nova descrição com o status alterado para {@link StatusTransacao#CANCELADO}.
     *
     * <p>Mantém os demais dados da transação, caracterizando o estorno. Tem
     * visibilidade de pacote para que apenas a raiz de agregado {@link Transacao}
     * dispare o cancelamento, preservando a regra de estorno.</p>
     *
     * @return nova instância da descrição com status cancelado.
     */
    Descricao cancelar() {
        return new Descricao(valor, dataHora, estabelecimento, nsu, codigoAutorizacao, StatusTransacao.CANCELADO);
    }

    /**
     * Retorna o valor da transação.
     *
     * @return valor da transação.
     */
    public BigDecimal getValor() {
        return valor;
    }

    /**
     * Retorna a data e hora da transação.
     *
     * @return data e hora da transação.
     */
    public LocalDateTime getDataHora() {
        return dataHora;
    }

    /**
     * Retorna o nome do estabelecimento.
     *
     * @return estabelecimento da transação.
     */
    public String getEstabelecimento() {
        return estabelecimento;
    }

    /**
     * Retorna o número sequencial único (NSU).
     *
     * @return NSU da transação.
     */
    public String getNsu() {
        return nsu;
    }

    /**
     * Retorna o código de autorização.
     *
     * @return código de autorização da transação.
     */
    public String getCodigoAutorizacao() {
        return codigoAutorizacao;
    }

    /**
     * Retorna o status atual da transação.
     *
     * @return status da transação.
     */
    public StatusTransacao getStatus() {
        return status;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Descricao descricao)) {
            return false;
        }
        return Objects.equals(valor, descricao.valor)
                && Objects.equals(dataHora, descricao.dataHora)
                && Objects.equals(estabelecimento, descricao.estabelecimento)
                && Objects.equals(nsu, descricao.nsu)
                && Objects.equals(codigoAutorizacao, descricao.codigoAutorizacao)
                && status == descricao.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor, dataHora, estabelecimento, nsu, codigoAutorizacao, status);
    }
}
