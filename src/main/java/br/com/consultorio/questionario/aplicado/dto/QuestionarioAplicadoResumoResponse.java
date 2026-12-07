package br.com.consultorio.questionario.aplicado.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Resumo de um questionário aplicado, usado na ficha do paciente.
 */
public record QuestionarioAplicadoResumoResponse(
        UUID id,
        String titulo,
        Instant aplicadoEm
) {
}
