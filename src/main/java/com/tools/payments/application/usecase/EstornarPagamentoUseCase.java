package com.tools.payments.application.usecase;

import com.tools.payments.domain.exception.TransacaoNaoEncontradaException;
import com.tools.payments.domain.model.Transacao;
import com.tools.payments.domain.port.TransacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Caso de uso responsável por estornar (cancelar) um pagamento existente.
 *
 * <p>Busca a transação pelo identificador e delega ao domínio a regra de estorno.</p>
 *
 * @since 1.0.0
 */
@Service
public class EstornarPagamentoUseCase {

    private static final Logger LOG = LoggerFactory.getLogger(EstornarPagamentoUseCase.class);

    private final TransacaoRepository transacaoRepository;

    /**
     * Cria o caso de uso.
     *
     * @param transacaoRepository porta de persistência de transações.
     */
    public EstornarPagamentoUseCase(final TransacaoRepository transacaoRepository) {
        this.transacaoRepository = transacaoRepository;
    }

    /**
     * Executa o estorno de um pagamento.
     *
     * @param id identificador da transação a ser estornada.
     * @return a transação com status cancelado.
     * @throws TransacaoNaoEncontradaException caso a transação não exista.
     */
    public Transacao executar(final String id) {
        LOG.info("Iniciando estorno de pagamento. id={}", id);

        final Transacao transacao = transacaoRepository.buscarPorId(id)
                .orElseThrow(() -> {
                    LOG.warn("Estorno solicitado para transação inexistente. id={}", id);
                    return new TransacaoNaoEncontradaException(id);
                });

        final Transacao estornada = transacao.estornar();
        final Transacao salva = transacaoRepository.salvar(estornada);

        LOG.info("Pagamento estornado com sucesso. id={}, status={}",
                salva.getId(), salva.getDescricao().getStatus());
        return salva;
    }
}
