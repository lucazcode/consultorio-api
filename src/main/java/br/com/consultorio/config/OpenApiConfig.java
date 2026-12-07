package br.com.consultorio.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Metadados da documentação OpenAPI e esquema de segurança Bearer.
 */
@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_BEARER = "bearerAuth";

    @Bean
    public OpenAPI consultorioOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API do Consultório")
                        .version("1.0.0")
                        .description("API REST de gestão de pacientes, anotações e questionários. "
                                + "Autentique-se em POST /api/v1/auth/login e envie o token no cabeçalho "
                                + "Authorization: Bearer <token>."))
                .components(new Components()
                        .addSecuritySchemes(ESQUEMA_BEARER, new SecurityScheme()
                                .name(ESQUEMA_BEARER)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
