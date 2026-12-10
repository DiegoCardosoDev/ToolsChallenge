package com.tools.payments;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Teste de carregamento do contexto da aplicação.
 *
 * <p>Garante que todos os beans (domínio, aplicação, infraestrutura) são
 * corretamente injetados e que a aplicação sobe sem erros.</p>
 *
 * @since 1.0.0
 */
@SpringBootTest
class PaymentsApplicationTests {

    @Test
    void contextLoads() {
    }
}
