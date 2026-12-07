package br.com.consultorio.auth;

import java.time.Instant;

/**
 * Token recém-gerado e sua expiração.
 *
 * @param valor    JWT compacto
 * @param expiraEm instante UTC de expiração
 */
public record TokenGerado(String valor, Instant expiraEm) {
}
