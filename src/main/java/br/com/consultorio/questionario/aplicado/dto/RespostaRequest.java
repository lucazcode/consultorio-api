package br.com.consultorio.questionario.aplicado.dto;

import br.com.consultorio.common.constantes.RegrasNegocio;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

/**
 * Resposta a uma pergunta do modelo.
 *
 * @param perguntaId         pergunta do modelo que está sendo respondida
 * @param texto              resposta de perguntas do tipo TEXTO
 * @param opcoesSelecionadas alternativas marcadas em perguntas de escolha (texto exato da alternativa)
 */
public record RespostaRequest(
        @NotNull(message = "A pergunta respondida é obrigatória.")
        UUID perguntaId,

        @Size(max = RegrasNegocio.TAMANHO_MAXIMO_RESPOSTA_TEXTO,
                message = "A resposta deve ter no máximo 5000 caracteres.")
        String texto,

        @Size(max = RegrasNegocio.MAXIMO_ALTERNATIVAS_PERGUNTA,
                message = "Selecione no máximo 20 alternativas.")
        List<String> opcoesSelecionadas
) {
}
