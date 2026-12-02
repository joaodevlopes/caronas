package br.edu.ifmg.caronas.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Título e descrição que aparecem no topo da página do Swagger.
 */
@Configuration
public class DocumentacaoApiConfig {

    @Bean
    public OpenAPI documentacao() {
        return new OpenAPI().info(new Info()
                .title("Plataforma de Caronas")
                .version("1.0.0")
                .description("""
                        API do trabalho de Engenharia de Software do IFMG Ribeirão das Neves.
                        O motorista publica uma carona, o passageiro busca, pede vaga e o motorista aprova ou recusa.
                        Cada ação gera avisos, consultados em /usuarios/{id}/avisos.
                        Não há login: quem usa o sistema é identificado pelo id enviado no JSON."""));
    }
}
