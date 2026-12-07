package br.com.consultorio.paciente;

import br.com.consultorio.common.constantes.MensagensErro;
import br.com.consultorio.common.exception.CampoErro;
import br.com.consultorio.common.exception.RegraNegocioException;
import br.com.consultorio.common.util.CpfUtils;
import br.com.consultorio.common.util.IdadeUtils;
import br.com.consultorio.common.util.TelefoneUtils;
import br.com.consultorio.common.util.TextoUtils;
import br.com.consultorio.paciente.dto.PacienteDados;
import br.com.consultorio.paciente.dto.PacienteRequest;
import br.com.consultorio.paciente.dto.ResponsavelDados;
import br.com.consultorio.responsavel.dto.ResponsavelRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Normaliza e valida as regras de domínio do paciente antes da persistência.
 * O responsável só é validado quando o paciente é menor de idade.
 */
@Component
public class PacienteNormalizador {

    private static final String CAMPO_RESPONSAVEL = "responsavel";
    private static final String PREFIXO_RESPONSAVEL = "responsavel.";

    private final Validator validator;
    private final Clock clock;

    public PacienteNormalizador(Validator validator, Clock clock) {
        this.validator = validator;
        this.clock = clock;
    }

    /**
     * Aplica normalização, valida idade, responsável, telefone e regras de medicação.
     *
     * @param request dados recebidos
     * @return dados prontos para persistência
     * @throws RegraNegocioException quando alguma regra de negócio é violada
     */
    public PacienteDados normalizar(PacienteRequest request) {
        LocalDate hoje = LocalDate.now(clock);
        List<CampoErro> erros = new ArrayList<>();

        String nome = TextoUtils.normalizarEspacos(request.nome());
        if (nome == null) {
            erros.add(new CampoErro("nome", "Nome é obrigatório."));
        }

        String cpf = CpfUtils.normalizar(request.cpf());
        if (!CpfUtils.isValid(cpf)) {
            erros.add(new CampoErro("cpf", MensagensErro.CPF_INVALIDO));
        }

        LocalDate dataNascimento = request.dataNascimento();
        if (dataNascimento == null) {
            erros.add(new CampoErro("dataNascimento", "Data de nascimento é obrigatória."));
        } else if (dataNascimento.isAfter(hoje)) {
            erros.add(new CampoErro("dataNascimento", MensagensErro.DATA_NASCIMENTO_FUTURA));
        }

        String telefone = TelefoneUtils.normalizar(request.telefone());
        if (!TelefoneUtils.isValid(telefone)) {
            erros.add(new CampoErro("telefone", MensagensErro.TELEFONE_INVALIDO));
        }

        if (request.sexo() == null) {
            erros.add(new CampoErro("sexo", "Sexo é obrigatório."));
        }
        if (request.escolaridade() == null) {
            erros.add(new CampoErro("escolaridade", "Escolaridade é obrigatória."));
        }

        boolean menorDeIdade = dataNascimento != null
                && !dataNascimento.isAfter(hoje)
                && IdadeUtils.ehMenorDeIdade(dataNascimento, hoje);

        ResponsavelDados responsavel = null;
        if (menorDeIdade) {
            if (request.responsavel() == null) {
                erros.add(new CampoErro(CAMPO_RESPONSAVEL, MensagensErro.RESPONSAVEL_OBRIGATORIO));
            } else {
                responsavel = normalizarResponsavel(request.responsavel(), hoje, erros);
            }
        }

        String detalhesMedico = request.passaPorMedico() ? TextoUtils.trimParaNulo(request.detalhesMedico()) : null;
        String detalhesMedicacao = null;
        if (request.tomaMedicacao()) {
            detalhesMedicacao = TextoUtils.trimParaNulo(request.detalhesMedicacao());
            if (detalhesMedicacao == null) {
                erros.add(new CampoErro("detalhesMedicacao", MensagensErro.DETALHES_MEDICACAO_OBRIGATORIOS));
            }
        }

        if (!erros.isEmpty()) {
            throw new RegraNegocioException(erros);
        }

        return new PacienteDados(
                nome,
                cpf,
                TextoUtils.trimParaNulo(request.rg()),
                dataNascimento,
                TextoUtils.trimParaNulo(request.endereco()),
                telefone,
                request.sexo(),
                TextoUtils.normalizarEmail(request.email()),
                request.passaPorMedico(),
                detalhesMedico,
                request.tomaMedicacao(),
                detalhesMedicacao,
                request.escolaridade(),
                TextoUtils.trimParaNulo(request.motivoConsulta()),
                responsavel);
    }

    private ResponsavelDados normalizarResponsavel(ResponsavelRequest request, LocalDate hoje, List<CampoErro> erros) {
        Set<ConstraintViolation<ResponsavelRequest>> violacoes = validator.validate(request);
        for (ConstraintViolation<ResponsavelRequest> violacao : violacoes) {
            String caminho = violacao.getPropertyPath().toString();
            String campo = caminho.isEmpty() ? CAMPO_RESPONSAVEL : PREFIXO_RESPONSAVEL + caminho;
            erros.add(new CampoErro(campo, violacao.getMessage()));
        }

        String telefone = TelefoneUtils.normalizar(request.telefone());
        if (!TelefoneUtils.isValid(telefone)) {
            erros.add(new CampoErro(PREFIXO_RESPONSAVEL + "telefone", MensagensErro.TELEFONE_INVALIDO));
        }

        if (request.dataNascimento() != null) {
            if (request.dataNascimento().isAfter(hoje)) {
                erros.add(new CampoErro(PREFIXO_RESPONSAVEL + "dataNascimento", MensagensErro.DATA_NASCIMENTO_FUTURA));
            } else if (IdadeUtils.ehMenorDeIdade(request.dataNascimento(), hoje)) {
                erros.add(new CampoErro(PREFIXO_RESPONSAVEL + "dataNascimento", MensagensErro.RESPONSAVEL_MAIORIDADE));
            }
        }

        return new ResponsavelDados(
                TextoUtils.normalizarEspacos(request.nome()),
                CpfUtils.normalizar(request.cpf()),
                TextoUtils.trimParaNulo(request.rg()),
                request.dataNascimento(),
                TextoUtils.trimParaNulo(request.endereco()),
                telefone,
                request.sexo(),
                TextoUtils.normalizarEmail(request.email()));
    }
}
