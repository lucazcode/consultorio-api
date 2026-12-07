package br.com.consultorio.questionario.dto;

import br.com.consultorio.common.constantes.RegrasNegocio;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Criação de um modelo de questionário. A ordem da lista define a ordem das perguntas.
 */
public record QuestionarioRequest(
        @NotBlank(message = "O título do questionário é obrigatório.")
        @Size(max = RegrasNegocio.TAMANHO_MAXIMO_TITULO,
                message = "O título deve ter no máximo 150 caracteres.")
        String titulo,

        @Size(max = RegrasNegocio.TAMANHO_MAXIMO_DESCRICAO_QUESTIONARIO,
                message = "A descrição deve ter no máximo 2000 caracteres.")
        String descricao,

        @NotEmpty(message = "Adicione ao menos uma pergunta.")
        @Size(max = RegrasNegocio.MAXIMO_PERGUNTAS_QUESTIONARIO,
                message = "O questionário pode ter no máximo 50 perguntas.")
        @Valid
        List<PerguntaRequest> perguntas
) {
}
