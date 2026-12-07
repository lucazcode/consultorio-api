package br.com.consultorio.paciente.dto;

import br.com.consultorio.anotacao.dto.AnotacaoResponse;
import br.com.consultorio.paciente.Escolaridade;
import br.com.consultorio.paciente.Sexo;
import br.com.consultorio.questionario.aplicado.dto.QuestionarioAplicadoResumoResponse;
import br.com.consultorio.responsavel.dto.ResponsavelResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Ficha completa do paciente no contrato consumido pelo frontend.
 *
 * @param questionarios resumo dos questionários aplicados; as respostas vêm de {@code GET /pacientes/{id}/questionarios}
 * @param menorDeIdade campo calculado somente-leitura
 * @param versao       versão atual, usada pelo frontend no PUT para concorrência otimista
 */
public record PacienteResponse(
        UUID id,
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
        ResponsavelResponse responsavel,
        List<AnotacaoResponse> anotacoes,
        List<QuestionarioAplicadoResumoResponse> questionarios,
        boolean menorDeIdade,
        long versao
) {
}
