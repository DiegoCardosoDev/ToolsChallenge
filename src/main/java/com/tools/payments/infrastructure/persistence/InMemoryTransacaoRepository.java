package com.tools.payments.infrastructure.persistence;

import com.tools.payments.domain.model.Transacao;
import com.tools.payments.domain.port.TransacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementação em memória da porta {@link TransacaoRepository}.
 *
 * <p>Utiliza um {@link ConcurrentHashMap} para armazenamento thread-safe, sem
 * dependência de banco de dados, conforme o escopo do desafio. Por implementar
 * a porta de domínio, pode ser substituída por uma implementação JPA/banco sem
 * impacto nas regras de negócio.</p>
 *
 * @since 1.0.0
 */
@Repository
public class InMemoryTransacaoRepository implements TransacaoRepository {

    private static final Logger LOG = LoggerFactory.getLogger(InMemoryTransacaoRepository.class);

    private final Map<String, Transacao> banco = new ConcurrentHashMap<>();

    /**
     * {@inheritDoc}
     */
    @Override
    public Transacao salvar(final Transacao transacao) {
        banco.put(transacao.getId(), transacao);
        LOG.debug("Transação persistida em memória. id={}, status={}",
                transacao.getId(), transacao.getDescricao().getStatus());
        return transacao;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Transacao> buscarPorId(final String id) {
        LOG.debug("Buscando transação em memória. id={}", id);
        return Optional.ofNullable(banco.get(id));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Transacao> listarTodas() {
        LOG.debug("Listando transações em memória. total={}", banco.size());
        return List.copyOf(banco.values());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean salvarSeAusente(final Transacao transacao) {
        final Transacao existente = banco.putIfAbsent(transacao.getId(), transacao);
        if (existente != null) {
            LOG.warn("Transação já existente, inserção ignorada. id={}", transacao.getId());
            return false;
        }
        LOG.debug("Transação persistida em memória. id={}, status={}",
                transacao.getId(), transacao.getDescricao().getStatus());
        return true;
    }
}
