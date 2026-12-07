package br.com.consultorio.common.security;

import java.util.UUID;

/**
 * Principal autenticado extraído do JWT. Contém apenas o identificador do profissional.
 *
 * @param id identificador do profissional
 */
public record UsuarioAutenticado(UUID id) {
}
