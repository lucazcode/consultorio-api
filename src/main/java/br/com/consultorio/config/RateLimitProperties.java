package br.com.consultorio.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Parâmetros do limitador simples de tentativas de login.
 *
 * @param maxTentativas quantidade máxima de falhas na janela
 * @param janela        duração da janela
 */
@Validated
@ConfigurationProperties(prefix = "app.login-rate-limit")
public record RateLimitProperties(
        @Min(value = 1, message = "O limite de tentativas deve ser positivo.") int maxTentativas,
        @NotNull(message = "A janela do limitador é obrigatória.") Duration janela
) {
}
