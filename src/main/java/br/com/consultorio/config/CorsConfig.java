package br.com.consultorio.config;

import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Configuração de CORS baseada nas origens permitidas por ambiente.
 */
@Configuration
public class CorsConfig {

    private static final long TEMPO_MAXIMO_PREFLIGHT_SEGUNDOS = 3600L;

    @Bean
    public CorsConfigurationSource corsConfigurationSource(CorsProperties properties) {
        CorsConfiguration configuracao = new CorsConfiguration();
        if (!properties.allowedOrigins().isEmpty()) {
            configuracao.setAllowedOriginPatterns(properties.allowedOrigins());
        }
        configuracao.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuracao.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "If-Match"));
        configuracao.setExposedHeaders(List.of("Location", "ETag"));
        configuracao.setAllowCredentials(false);
        configuracao.setMaxAge(TEMPO_MAXIMO_PREFLIGHT_SEGUNDOS);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuracao);
        return source;
    }
}
