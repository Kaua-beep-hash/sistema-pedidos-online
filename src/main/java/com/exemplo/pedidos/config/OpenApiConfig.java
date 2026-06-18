package com.exemplo.pedidos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Sistema de Pedidos Online - API")
                        .version("1.0.0")
                        .description("API REST para gerenciamento de clientes, produtos e pedidos, com controle de estoque e regras de negócio.")
                        .contact(new Contact().name("Equipe de Backend").email("backend@exemplo.com")));
    }
}
