package br.com.consultorio.common.exception;

/**
 * Erro de validação associado a um campo do corpo da requisição.
 *
 * @param campo    caminho do campo, por exemplo {@code responsavel.cpf}
 * @param mensagem mensagem legível em português
 */
public record CampoErro(String campo, String mensagem) {
}
