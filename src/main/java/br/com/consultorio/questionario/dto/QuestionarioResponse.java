package br.com.consultorio.questionario.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Modelo de questionário completo, com as perguntas na ordem de exibição.
 */
public record QuestionarioResponse(
        UUID id,
        String titulo,
        String descricao,
        Instant criadoEm,
        List<PerguntaResponse> perguntas
) {
}
