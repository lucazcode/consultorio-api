package br.com.consultorio.anotacao.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Corpo de criação de anotação. O cliente nunca informa {@code criadaEm}.
 */
public record AnotacaoRequest(
        @NotBlank(message = "O texto da anotação é obrigatório.")
        String texto
) {
}
