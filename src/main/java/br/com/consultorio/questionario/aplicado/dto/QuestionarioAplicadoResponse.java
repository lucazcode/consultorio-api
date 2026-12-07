package br.com.consultorio.questionario.aplicado.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Questionário aplicado completo.
 *
 * @param questionarioId modelo de origem, ou {@code null} se ele já foi excluído
 */
public record QuestionarioAplicadoResponse(
        UUID id,
        UUID questionarioId,
        String titulo,
        String descricao,
        Instant aplicadoEm,
        List<ItemAplicadoResponse> respostas
) {
}
