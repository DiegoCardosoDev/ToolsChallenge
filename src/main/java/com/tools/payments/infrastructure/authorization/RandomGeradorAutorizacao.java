package com.tools.payments.infrastructure.authorization;

import com.tools.payments.application.port.GeradorAutorizacao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * Implementação da porta {@link GeradorAutorizacao} baseada em números aleatórios
 * seguros.
 *
 * <p>Gera o NSU com 10 dígitos e o código de autorização com 9 dígitos, seguindo
 * o formato dos exemplos do contrato.</p>
 *
 * @since 1.0.0
 */
@Component
public class RandomGeradorAutorizacao implements GeradorAutorizacao {

    private static final Logger LOG = LoggerFactory.getLogger(RandomGeradorAutorizacao.class);

    private static final int LIMITE = 1_000_000_000;

    private final SecureRandom random = new SecureRandom();

    /**
     * {@inheritDoc}
     */
    @Override
    public String gerarNsu() {
        final String nsu = String.format("%010d", random.nextInt(LIMITE));
        LOG.debug("NSU gerado: {}", nsu);
        return nsu;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String gerarCodigoAutorizacao() {
        final String codigo = String.format("%09d", random.nextInt(LIMITE));
        LOG.debug("Código de autorização gerado: {}", codigo);
        return codigo;
    }
}
