package br.com.consultorio.config;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Limite configurável do texto de anotação.
 *
 * @param maxLength tamanho máximo em caracteres
 */
@Validated
@ConfigurationProperties(prefix = "app.anotacao")
public record AnotacaoProperties(
        @Min(value = 1, message = "O tamanho máximo da anotação deve ser positivo.") int maxLength
) {
}
