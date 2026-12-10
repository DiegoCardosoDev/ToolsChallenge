package com.tools.payments.infrastructure.web.mapper;

import com.tools.payments.application.command.CriarPagamentoCommand;
import com.tools.payments.domain.enums.TipoPagamento;
import com.tools.payments.domain.model.Descricao;
import com.tools.payments.domain.model.FormaPagamento;
import com.tools.payments.domain.model.Transacao;
import com.tools.payments.infrastructure.web.dto.DescricaoRequest;
import com.tools.payments.infrastructure.web.dto.DescricaoResponse;
import com.tools.payments.infrastructure.web.dto.FormaPagamentoRequest;
import com.tools.payments.infrastructure.web.dto.FormaPagamentoResponse;
import com.tools.payments.infrastructure.web.dto.PagamentoRequest;
import com.tools.payments.infrastructure.web.dto.PagamentoResponse;
import com.tools.payments.infrastructure.web.dto.TransacaoRequest;
import com.tools.payments.infrastructure.web.dto.TransacaoResponse;
import com.tools.payments.infrastructure.web.exception.RequisicaoInvalidaException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Mapper responsável por converter entre os DTOs web e os modelos de domínio.
 *
 * <p>Concentra a tradução do formato de transporte (texto do contrato JSON) para
 * os tipos ricos do domínio ({@link BigDecimal}, {@link LocalDateTime},
 * {@link TipoPagamento}) e vice-versa.</p>
 *
 * @since 1.0.0
 */
@Component
public class PagamentoMapper {

    private static final DateTimeFormatter DATA_HORA_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm:ss").withResolverStyle(ResolverStyle.STRICT);

    /**
     * Converte a requisição de pagamento em um comando de aplicação.
     *
     * @param request requisição de pagamento.
     * @return comando pronto para o caso de uso de criação.
     * @throws RequisicaoInvalidaException caso valor ou data/hora sejam inválidos.
     */
    public CriarPagamentoCommand toCommand(final PagamentoRequest request) {
        final TransacaoRequest transacao = request.transacao();
        final DescricaoRequest descricao = transacao.descricao();
        final FormaPagamentoRequest formaPagamento = transacao.formaPagamento();

        return new CriarPagamentoCommand(
                transacao.id(),
                transacao.cartao(),
                parseValor(descricao.valor()),
                parseDataHora(descricao.dataHora()),
                descricao.estabelecimento(),
                TipoPagamento.fromValor(formaPagamento.tipo()),
                formaPagamento.parcelas());
    }

    /**
     * Converte uma transação de domínio em resposta de pagamento.
     *
     * @param transacao transação de domínio.
     * @return DTO de resposta.
     */
    public PagamentoResponse toResponse(final Transacao transacao) {
        final Descricao descricao = transacao.getDescricao();
        final FormaPagamento formaPagamento = transacao.getFormaPagamento();

        final DescricaoResponse descricaoResponse = new DescricaoResponse(
                formatarValor(descricao.getValor()),
                descricao.getDataHora().format(DATA_HORA_FORMATTER),
                descricao.getEstabelecimento(),
                descricao.getNsu(),
                descricao.getCodigoAutorizacao(),
                descricao.getStatus().name());

        final FormaPagamentoResponse formaPagamentoResponse = new FormaPagamentoResponse(
                formaPagamento.getTipo().getValor(),
                formaPagamento.getParcelas());

        final TransacaoResponse transacaoResponse = new TransacaoResponse(
                transacao.getCartao(),
                transacao.getId(),
                descricaoResponse,
                formaPagamentoResponse);

        return new PagamentoResponse(transacaoResponse);
    }

    /**
     * Converte o texto do valor para {@link BigDecimal}.
     *
     * @param valor valor em texto.
     * @return valor convertido.
     * @throws RequisicaoInvalidaException caso o texto não represente um decimal válido.
     */
    private BigDecimal parseValor(final String valor) {
        try {
            return new BigDecimal(valor);
        } catch (final NumberFormatException ex) {
            throw new RequisicaoInvalidaException("Valor inválido: " + valor);
        }
    }

    /**
     * Converte o texto da data/hora para {@link LocalDateTime}.
     *
     * @param dataHora data/hora em texto.
     * @return data/hora convertida.
     * @throws RequisicaoInvalidaException caso o texto não represente uma data/hora válida.
     */
    private LocalDateTime parseDataHora(final String dataHora) {
        try {
            return LocalDateTime.parse(dataHora, DATA_HORA_FORMATTER);
        } catch (final DateTimeParseException ex) {
            throw new RequisicaoInvalidaException("Data/hora inválida: " + dataHora);
        }
    }

    /**
     * Formata o valor com duas casas decimais para o contrato de resposta.
     *
     * @param valor valor a ser formatado.
     * @return valor formatado (ex.: {@code 50.00}).
     */
    private String formatarValor(final BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
