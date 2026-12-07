package br.com.consultorio.questionario.dto;

import br.com.consultorio.common.constantes.RegrasNegocio;
import br.com.consultorio.questionario.TipoPergunta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Pergunta de um questionário em criação.
 *
 * @param obrigatoria quando omitido, a pergunta é opcional
 * @param opcoes      alternativas, obrigatórias (mínimo de 2) para perguntas de escolha e ignoradas para texto
 */
public record PerguntaRequest(
        @NotBlank(message = "O enunciado da pergunta é obrigatório.")
        @Size(max = RegrasNegocio.TAMANHO_MAXIMO_ENUNCIADO,
                message = "O enunciado deve ter no máximo 500 caracteres.")
        String enunciado,

        @NotNull(message = "O tipo da pergunta é obrigatório.")
        TipoPergunta tipo,

        Boolean obrigatoria,

        @Size(max = RegrasNegocio.MAXIMO_ALTERNATIVAS_PERGUNTA,
                message = "Cada pergunta pode ter no máximo 20 alternativas.")
        List<String> opcoes
) {
}
