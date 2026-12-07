package br.com.consultorio.paciente.dto;

import br.com.consultorio.paciente.Escolaridade;
import br.com.consultorio.paciente.Sexo;
import java.time.LocalDate;

/**
 * Dados já normalizados e validados pelo domínio, prontos para persistência.
 */
public record PacienteDados(
        String nome,
        String cpf,
        String rg,
        LocalDate dataNascimento,
        String endereco,
        String telefone,
        Sexo sexo,
        String email,
        boolean passaPorMedico,
        String detalhesMedico,
        boolean tomaMedicacao,
        String detalhesMedicacao,
        Escolaridade escolaridade,
        String motivoConsulta,
        ResponsavelDados responsavel
) {
}
