package br.com.consultorio.common.exception;

/**
 * Limite de tentativas de login excedido. Retorna HTTP 429.
 */
public class MuitasTentativasException extends RuntimeException {

    public MuitasTentativasException(String mensagem) {
        super(mensagem);
    }
}
