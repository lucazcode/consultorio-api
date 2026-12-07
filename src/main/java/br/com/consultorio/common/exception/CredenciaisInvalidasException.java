package br.com.consultorio.common.exception;

/**
 * Falha de autenticação sem revelar se o e-mail existe. Retorna HTTP 401.
 */
public class CredenciaisInvalidasException extends RuntimeException {

    public CredenciaisInvalidasException() {
        super("Credenciais inválidas.");
    }
}
