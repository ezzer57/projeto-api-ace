package br.com.williammodas.estoque.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentação interativa em http://localhost:8080/swagger-ui.html (RNF05). */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiWilliamModas() {
        return new OpenAPI().info(new Info()
                .title("William Modas — API de Estoque")
                .version("1.0.0")
                .description("MVP de controle de estoque por grade (tamanho/cor), movimentações rastreáveis "
                        + "e relatórios de reposição. ACE 8 — Análise e Projeto de Sistemas II — UniCatólica."));
    }
}
