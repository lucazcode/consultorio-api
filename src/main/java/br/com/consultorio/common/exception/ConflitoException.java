package br.com.consultorio.common.exception;

/**
 * Conflito de unicidade ou de concorrência otimista. Retorna HTTP 409.
 */
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
