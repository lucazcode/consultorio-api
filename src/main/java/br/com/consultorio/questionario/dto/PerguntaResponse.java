package br.com.consultorio.questionario.dto;

import br.com.consultorio.questionario.TipoPergunta;
import java.util.List;
import java.util.UUID;

/**
 * Pergunta de um modelo de questionário.
 */
public record PerguntaResponse(
        UUID id,
        int ordem,
        String enunciado,
        TipoPergunta tipo,
        boolean obrigatoria,
        List<String> opcoes
) {
}
