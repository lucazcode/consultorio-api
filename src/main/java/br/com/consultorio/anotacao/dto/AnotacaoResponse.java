package br.com.consultorio.anotacao.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Anotação retornada ao cliente.
 */
public record AnotacaoResponse(
        UUID id,
        String texto,
        Instant criadaEm
) {
}
