package br.com.consultorio.auth.dto;

import java.util.UUID;

/**
 * Identificação básica do profissional autenticado.
 */
public record ProfissionalResumo(
        UUID id,
        String nome,
        String email
) {
}
