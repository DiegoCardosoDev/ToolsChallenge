package com.tools.payments.domain.port;

import com.tools.payments.domain.model.Transacao;

import java.util.List;
import java.util.Optional;

/**
 * Porta de saída para persistência de transações.
 *
 * <p>Define o contrato de armazenamento utilizado pela camada de aplicação,
 * mantendo o domínio independente da tecnologia de persistência. A implementação
 * concreta (em memória ou banco de dados) fica na camada de infraestrutura.</p>
 *
 * @since 1.0.0
 */
public interface TransacaoRepository {

    /**
     * Persiste uma transação.
     *
     * @param transacao transação a ser salva; não pode ser nula.
     * @return a transação persistida.
     */
    Transacao salvar(Transacao transacao);

    /**
     * Busca uma transação pelo identificador.
     *
     * @param id identificador da transação.
     * @return {@link Optional} contendo a transação, se encontrada.
     */
    Optional<Transacao> buscarPorId(String id);

    /**
     * Lista todas as transações persistidas.
     *
     * @return lista de transações; vazia caso não exista nenhuma.
     */
    List<Transacao> listarTodas();

    /**
     * Persiste uma transação somente se ainda não existir outra com o mesmo id.
     *
     * <p>A verificação e a inserção devem ocorrer de forma atômica, para evitar
     * corrida entre requisições concorrentes que usem o mesmo identificador.</p>
     *
     * @param transacao transação a ser salva; não pode ser nula.
     * @return {@code true} se a transação foi inserida; {@code false} se já existia
     *         uma transação com o mesmo id.
     */
    boolean salvarSeAusente(Transacao transacao);
}
