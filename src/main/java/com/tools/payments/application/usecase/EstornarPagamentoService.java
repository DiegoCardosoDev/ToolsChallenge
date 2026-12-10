package com.tools.payments.application.usecase;

import com.tools.payments.application.port.in.EstornarPagamentoUseCase;
import com.tools.payments.domain.exception.TransacaoNaoEncontradaException;
import com.tools.payments.domain.model.Transacao;
import com.tools.payments.domain.port.TransacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Implementação do caso de uso de estorno de pagamento.
 *
 * <p>Busca a transação pelo identificador e delega ao domínio a regra de estorno.</p>
 *
 * @since 1.0.0
 */
@Service
public class EstornarPagamentoService implements EstornarPagamentoUseCase {

    private static final Logger LOG = LoggerFactory.getLogger(EstornarPagamentoService.class);

    private final TransacaoRepository transacaoRepository;

    /**
     * Cria o serviço de aplicação.
     *
     * @param transacaoRepository porta de persistência de transações.
     */
    public EstornarPagamentoService(final TransacaoRepository transacaoRepository) {
        this.transacaoRepository = transacaoRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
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
