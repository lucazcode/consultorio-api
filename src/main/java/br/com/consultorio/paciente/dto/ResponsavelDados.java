package br.com.consultorio.paciente.dto;

import br.com.consultorio.paciente.Sexo;
import java.time.LocalDate;

/**
 * Dados normalizados do responsável legal.
 */
public record ResponsavelDados(
        String nome,
        String cpf,
        String rg,
        LocalDate dataNascimento,
        String endereco,
        String telefone,
        Sexo sexo,
        String email
) {
}
