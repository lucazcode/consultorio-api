package br.com.consultorio.paciente.dto;

import br.com.consultorio.paciente.Sexo;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Resumo retornado na listagem paginada de pacientes.
 */
public record PacienteResumoResponse(
        UUID id,
        String nome,
        LocalDate dataNascimento,
        String telefone,
        Sexo sexo,
        boolean menorDeIdade
) {
}
