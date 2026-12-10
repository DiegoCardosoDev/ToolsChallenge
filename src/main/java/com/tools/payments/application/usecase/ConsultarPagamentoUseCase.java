package com.tools.payments.application.usecase;

import com.tools.payments.domain.exception.TransacaoNaoEncontradaException;
import com.tools.payments.domain.model.Transacao;
import com.tools.payments.domain.port.TransacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Caso de uso responsável por consultar pagamentos.
 *
 * <p>Permite buscar uma transação pelo identificador ou listar todas as
 * transações existentes.</p>
 *
 * @since 1.0.0
 */
@Service
public class ConsultarPagamentoUseCase {

    private static final Logger LOG = LoggerFactory.getLogger(ConsultarPagamentoUseCase.class);

    private final TransacaoRepository transacaoRepository;

    /**
     * Cria o caso de uso.
     *
     * @param transacaoRepository porta de persistência de transações.
     */
    public ConsultarPagamentoUseCase(final TransacaoRepository transacaoRepository) {
        this.transacaoRepository = transacaoRepository;
    }

    /**
     * Busca uma transação pelo identificador.
     *
     * @param id identificador da transação.
     * @return a transação encontrada.
     * @throws TransacaoNaoEncontradaException caso a transação não exista.
     */
    public Transacao buscarPorId(final String id) {
        LOG.info("Consultando pagamento por id. id={}", id);
        return transacaoRepository.buscarPorId(id)
                .orElseThrow(() -> {
                    LOG.warn("Consulta para transação inexistente. id={}", id);
                    return new TransacaoNaoEncontradaException(id);
                });
    }

    /**
     * Lista todas as transações.
     *
     * @return lista de transações; vazia caso não exista nenhuma.
     */
    public List<Transacao> listarTodas() {
        LOG.info("Listando todos os pagamentos.");
        final List<Transacao> transacoes = transacaoRepository.listarTodas();
        LOG.info("Total de pagamentos encontrados: {}", transacoes.size());
        return transacoes;
    }
}
