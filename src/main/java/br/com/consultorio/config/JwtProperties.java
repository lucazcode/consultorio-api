package br.com.consultorio.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Propriedades do JWT. O segredo é obrigatório em todos os perfis.
 *
 * @param secret     segredo HMAC, com pelo menos 32 bytes
 * @param expiration validade do token
 */
@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        @NotBlank(message = "O segredo JWT é obrigatório.") String secret,
        @NotNull(message = "A expiração do JWT é obrigatória.") Duration expiration
) {
}
