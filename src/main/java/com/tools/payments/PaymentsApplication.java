package com.tools.payments;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe de inicialização da API de Pagamentos.
 *
 * <p>Responsável por inicializar o contexto do Spring Boot e expor os endpoints
 * REST definidos nas camadas de aplicação e infraestrutura.</p>
 *
 * @since 1.0.0
 */
@SpringBootApplication
public class PaymentsApplication {

    /**
     * Ponto de entrada da aplicação.
     *
     * @param args argumentos de linha de comando repassados ao Spring Boot.
     */
    public static void main(final String[] args) {
        SpringApplication.run(PaymentsApplication.class, args);
    }
}
