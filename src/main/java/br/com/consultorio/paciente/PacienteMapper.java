package br.com.consultorio.paciente;

import br.com.consultorio.anotacao.Anotacao;
import br.com.consultorio.anotacao.AnotacaoMapper;
import br.com.consultorio.anotacao.dto.AnotacaoResponse;
import br.com.consultorio.common.util.IdadeUtils;
import br.com.consultorio.paciente.dto.PacienteDados;
import br.com.consultorio.paciente.dto.PacienteResponse;
import br.com.consultorio.paciente.dto.PacienteResumoResponse;
import br.com.consultorio.profissional.Profissional;
import br.com.consultorio.questionario.aplicado.QuestionarioAplicado;
import br.com.consultorio.questionario.aplicado.QuestionarioAplicadoMapper;
import br.com.consultorio.questionario.aplicado.dto.QuestionarioAplicadoResumoResponse;
import br.com.consultorio.responsavel.Responsavel;
import br.com.consultorio.responsavel.ResponsavelMapper;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Mapper manual entre a entidade Paciente e os DTOs do contrato.
 */
@Component
public class PacienteMapper {

    private final ResponsavelMapper responsavelMapper;
    private final AnotacaoMapper anotacaoMapper;
    private final QuestionarioAplicadoMapper questionarioMapper;
    private final Clock clock;

    public PacienteMapper(
            ResponsavelMapper responsavelMapper,
            AnotacaoMapper anotacaoMapper,
            QuestionarioAplicadoMapper questionarioMapper,
            Clock clock) {
        this.responsavelMapper = responsavelMapper;
        this.anotacaoMapper = anotacaoMapper;
        this.questionarioMapper = questionarioMapper;
        this.clock = clock;
    }

    /**
     * Cria uma entidade a partir dos dados normalizados.
     *
     * @param dados       dados validados
     * @param profissional profissional proprietário
     * @return nova entidade
     */
    public Paciente paraEntidade(PacienteDados dados, Profissional profissional) {
        Paciente paciente = new Paciente(profissional);
        atualizarEntidade(paciente, dados);
        return paciente;
    }

    /**
     * Copia os dados normalizados para a entidade, incluindo o responsável quando presente.
     *
     * @param paciente entidade de destino
     * @param dados    dados validados
     */
    public void atualizarEntidade(Paciente paciente, PacienteDados dados) {
        paciente.setNome(dados.nome());
        paciente.setCpf(dados.cpf());
        paciente.setRg(dados.rg());
        paciente.setDataNascimento(dados.dataNascimento());
        paciente.setEndereco(dados.endereco());
        paciente.setTelefone(dados.telefone());
        paciente.setSexo(dados.sexo());
        paciente.setEmail(dados.email());
        paciente.setPassaPorMedico(dados.passaPorMedico());
        paciente.setDetalhesMedico(dados.detalhesMedico());
        paciente.setTomaMedicacao(dados.tomaMedicacao());
        paciente.setDetalhesMedicacao(dados.detalhesMedicacao());
        paciente.setEscolaridade(dados.escolaridade());
        paciente.setMotivoConsulta(dados.motivoConsulta());

        if (dados.responsavel() == null) {
            paciente.removerResponsavel();
            return;
        }

        Responsavel responsavel = paciente.getResponsavel();
        if (responsavel == null) {
            responsavel = responsavelMapper.paraEntidade(dados.responsavel());
            paciente.definirResponsavel(responsavel);
        } else {
            responsavelMapper.atualizarEntidade(responsavel, dados.responsavel());
        }
    }

    /**
     * Converte a ficha completa para resposta.
     *
     * @param paciente entidade com coleções carregadas
     * @return DTO completo
     */
    public PacienteResponse paraResponse(Paciente paciente) {
        List<AnotacaoResponse> anotacoes = paciente.getAnotacoes().stream()
                .sorted(Comparator.comparing(Anotacao::getCriadaEm).reversed())
                .map(anotacaoMapper::paraResponse)
                .toList();

        List<QuestionarioAplicadoResumoResponse> questionarios = paciente.getQuestionarios().stream()
                .sorted(Comparator.comparing(QuestionarioAplicado::getAplicadoEm).reversed())
                .map(questionarioMapper::paraResumo)
                .toList();

        boolean menorDeIdade = IdadeUtils.ehMenorDeIdade(
                paciente.getDataNascimento(),
                LocalDate.now(clock));

        return new PacienteResponse(
                paciente.getId(),
                paciente.getNome(),
                paciente.getCpf(),
                paciente.getRg(),
                paciente.getDataNascimento(),
                paciente.getEndereco(),
                paciente.getTelefone(),
                paciente.getSexo(),
                paciente.getEmail(),
                paciente.isPassaPorMedico(),
                paciente.getDetalhesMedico(),
                paciente.isTomaMedicacao(),
                paciente.getDetalhesMedicacao(),
                paciente.getEscolaridade(),
                paciente.getMotivoConsulta(),
                responsavelMapper.paraResponse(paciente.getResponsavel()),
                anotacoes,
                questionarios,
                menorDeIdade,
                paciente.getVersao());
    }

    /**
     * Converte o paciente para o resumo da listagem.
     *
     * @param paciente entidade
     * @return DTO de resumo
     */
    public PacienteResumoResponse paraResumo(Paciente paciente) {
        boolean menorDeIdade = IdadeUtils.ehMenorDeIdade(
                paciente.getDataNascimento(),
                LocalDate.now(clock));
        return new PacienteResumoResponse(
                paciente.getId(),
                paciente.getNome(),
                paciente.getDataNascimento(),
                paciente.getTelefone(),
                paciente.getSexo(),
                menorDeIdade);
    }
}
