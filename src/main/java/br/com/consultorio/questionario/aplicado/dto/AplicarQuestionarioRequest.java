package br.com.consultorio.questionario.aplicado.dto;

import br.com.consultorio.common.constantes.RegrasNegocio;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

/**
 * Aplicação de um modelo existente a um paciente, já com as respostas.
 *
 * @param questionarioId modelo criado no menu Questionários
 * @param respostas      respostas por pergunta; perguntas obrigatórias precisam estar respondidas
 */
public record AplicarQuestionarioRequest(
        @NotNull(message = "Selecione o questionário a ser aplicado.")
        UUID questionarioId,

        @Size(max = RegrasNegocio.MAXIMO_PERGUNTAS_QUESTIONARIO,
                message = "Número de respostas acima do limite de perguntas.")
        @Valid
        List<RespostaRequest> respostas
) {
}
