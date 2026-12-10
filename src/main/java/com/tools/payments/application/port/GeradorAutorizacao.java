package com.tools.payments.application.port;

/**
 * Porta de saída responsável por gerar os identificadores de autorização de uma
 * transação (NSU e código de autorização).
 *
 * <p>Abstrai a origem dos dados (aleatória, integração externa etc.), permitindo
 * que os casos de uso permaneçam determinísticos e testáveis.</p>
 *
 * @since 1.0.0
 */
public interface GeradorAutorizacao {

    /**
     * Gera o número sequencial único (NSU) da transação.
     *
     * @return NSU gerado.
     */
    String gerarNsu();

    /**
     * Gera o código de autorização da transação.
     *
     * @return código de autorização gerado.
     */
    String gerarCodigoAutorizacao();
}
