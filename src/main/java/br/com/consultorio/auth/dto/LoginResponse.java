package br.com.consultorio.auth.dto;

import java.time.Instant;

/**
 * Resposta de autenticação.
 *
 * @param token     JWT assinado
 * @param tipo      esquema de autenticação, sempre Bearer
 * @param expiraEm  instante UTC de expiração
 * @param profissional dados públicos do profissional
 */
public record LoginResponse(
        String token,
        String tipo,
        Instant expiraEm,
        ProfissionalResumo profissional
) {
}
