package br.com.consultorio.questionario.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Item da listagem de modelos de questionário.
 */
public record QuestionarioResumoResponse(
        UUID id,
        String titulo,
        String descricao,
        int totalPerguntas,
        Instant criadoEm
) {
}
