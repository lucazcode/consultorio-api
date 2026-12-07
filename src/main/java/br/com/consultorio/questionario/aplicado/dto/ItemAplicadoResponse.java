package br.com.consultorio.questionario.aplicado.dto;

import br.com.consultorio.questionario.TipoPergunta;
import java.util.List;

/**
 * Pergunta (cópia do momento da aplicação) com a resposta dada.
 */
public record ItemAplicadoResponse(
        int ordem,
        String enunciado,
        TipoPergunta tipo,
        boolean obrigatoria,
        List<String> opcoes,
        String texto,
        List<String> opcoesSelecionadas
) {
}
