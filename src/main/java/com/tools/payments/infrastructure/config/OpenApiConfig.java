package com.tools.payments.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração da documentação OpenAPI (Swagger) da API.
 *
 * <p>Define os metadados exibidos na interface do Swagger UI.</p>
 *
 * @since 1.0.0
 */
@Configuration
public class OpenApiConfig {

    /**
     * Cria o bean de configuração do OpenAPI.
     *
     * @return configuração do OpenAPI com título, descrição e versão.
     */
    @Bean
    public OpenAPI pagamentosOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Tools Payments API")
                        .description("API de Pagamentos - criação, estorno e consulta de transações.")
                        .version("1.0.0")
                        .contact(new Contact().name("Diego Nogueira"))
                        .license(new License().name("MIT")));
    }
}
