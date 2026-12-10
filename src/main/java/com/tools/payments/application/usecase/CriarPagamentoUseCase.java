package com.tools.payments.application.usecase;

import com.tools.payments.application.command.CriarPagamentoCommand;
import com.tools.payments.application.port.GeradorAutorizacao;
import com.tools.payments.domain.enums.StatusTransacao;
import com.tools.payments.domain.exception.TransacaoJaExistenteException;
import com.tools.payments.domain.model.Descricao;
import com.tools.payments.domain.model.FormaPagamento;
import com.tools.payments.domain.model.Transacao;
import com.tools.payments.domain.port.TransacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Caso de uso responsável por criar (autorizar) um novo pagamento.
 *
 * <p>Valida a unicidade do identificador, gera NSU e código de autorização,
 * monta o agregado de transação e o persiste através da porta de repositório.</p>
 *
 * @since 1.0.0
 */
@Service
public class CriarPagamentoUseCase {

    private static final Logger LOG = LoggerFactory.getLogger(CriarPagamentoUseCase.class);

    private final TransacaoRepository transacaoRepository;
    private final GeradorAutorizacao geradorAutorizacao;

    /**
     * Cria o caso de uso.
     *
     * @param transacaoRepository porta de persistência de transações.
     * @param geradorAutorizacao  porta de geração de NSU e código de autorização.
     */
    public CriarPagamentoUseCase(final TransacaoRepository transacaoRepository,
                                 final GeradorAutorizacao geradorAutorizacao) {
        this.transacaoRepository = transacaoRepository;
        this.geradorAutorizacao = geradorAutorizacao;
    }

    /**
     * Executa a criação de um pagamento.
     *
     * @param command dados do pagamento a ser criado.
     * @return a transação criada e autorizada.
     * @throws TransacaoJaExistenteException caso já exista transação com o mesmo id.
     */
    public Transacao executar(final CriarPagamentoCommand command) {
        LOG.info("Iniciando criação de pagamento. id={}", command.id());

        if (transacaoRepository.existePorId(command.id())) {
            LOG.warn("Tentativa de criar pagamento com id duplicado. id={}", command.id());
            throw new TransacaoJaExistenteException(command.id());
        }

        final String nsu = geradorAutorizacao.gerarNsu();
        final String codigoAutorizacao = geradorAutorizacao.gerarCodigoAutorizacao();

        final Descricao descricao = new Descricao(
                command.valor(),
                command.dataHora(),
                command.estabelecimento(),
                nsu,
                codigoAutorizacao,
                StatusTransacao.AUTORIZADO);

        final FormaPagamento formaPagamento = new FormaPagamento(command.tipo(), command.parcelas());

        final Transacao transacao = new Transacao(
                command.id(),
                command.cartao(),
                descricao,
                formaPagamento);

        final Transacao salva = transacaoRepository.salvar(transacao);
        LOG.info("Pagamento criado com sucesso. id={}, status={}", salva.getId(), salva.getDescricao().getStatus());
        return salva;
    }
}
