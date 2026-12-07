package br.com.consultorio.config;

import br.com.consultorio.anotacao.Anotacao;
import br.com.consultorio.anotacao.AnotacaoRepository;
import br.com.consultorio.paciente.Escolaridade;
import br.com.consultorio.paciente.Paciente;
import br.com.consultorio.paciente.PacienteRepository;
import br.com.consultorio.paciente.PacienteService;
import br.com.consultorio.paciente.Sexo;
import br.com.consultorio.paciente.dto.PacienteRequest;
import br.com.consultorio.paciente.dto.PacienteResponse;
import br.com.consultorio.profissional.Profissional;
import br.com.consultorio.profissional.ProfissionalRepository;
import br.com.consultorio.responsavel.dto.ResponsavelRequest;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Popula o perfil dev com um profissional de teste e os pacientes de exemplo.
 * Nunca é executado em produção. Nenhum dado pessoal é escrito nos logs.
 */
@Component
@Profile("dev")
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DevSeedRunner implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DevSeedRunner.class);

    private static final String EMAIL_PROFISSIONAL = "profissional@consultorio.test";
    private static final String SENHA_PROFISSIONAL = "Consultorio@123";
    private static final String NOME_PROFISSIONAL = "Dra. Helena Prado";
    private static final int DIAS_NO_ANO = 365;
    private static final int MESES_APOS_NASCIMENTO = 3;

    private final ProfissionalRepository profissionalRepository;
    private final PacienteRepository pacienteRepository;
    private final PacienteService pacienteService;
    private final AnotacaoRepository anotacaoRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public DevSeedRunner(
            ProfissionalRepository profissionalRepository,
            PacienteRepository pacienteRepository,
            PacienteService pacienteService,
            AnotacaoRepository anotacaoRepository,
            PasswordEncoder passwordEncoder,
            Clock clock) {
        this.profissionalRepository = profissionalRepository;
        this.pacienteRepository = pacienteRepository;
        this.pacienteService = pacienteService;
        this.anotacaoRepository = anotacaoRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (profissionalRepository.existsByEmailIgnoreCase(EMAIL_PROFISSIONAL)) {
            return;
        }

        Profissional profissional = profissionalRepository.saveAndFlush(new Profissional(
                NOME_PROFISSIONAL,
                EMAIL_PROFISSIONAL,
                passwordEncoder.encode(SENHA_PROFISSIONAL),
                Instant.now(clock)));

        PacienteResponse ana = pacienteService.criar(profissional.getId(), pacienteAdultoAna());
        PacienteResponse lucas = pacienteService.criar(profissional.getId(), pacienteMenorLucas());
        pacienteService.criar(profissional.getId(), pacienteAdultoCarlos());
        pacienteService.criar(profissional.getId(), pacienteAdultoJuliana());
        PacienteResponse pedro = pacienteService.criar(profissional.getId(), pacienteMenorPedro());
        PacienteResponse marina = pacienteService.criar(profissional.getId(), pacienteAdultoMarina());
        PacienteResponse rafael = pacienteService.criar(profissional.getId(), pacienteAdultoRafael());
        pacienteService.criar(profissional.getId(), pacienteMenorSofia());

        criarAnotacao(ana.id(), 7, "Paciente relatou melhora na qualidade do sono após ajustes na rotina noturna. "
                + "Trabalhamos técnicas de respiração e revisamos os combinados para a semana.");
        criarAnotacao(ana.id(), 14, "Sessão focada em identificação de gatilhos de ansiedade no ambiente de trabalho. "
                + "Boa adesão aos exercícios propostos.");
        criarAnotacao(lucas.id(), 3, "Lucas trouxe avanços na organização dos estudos e relatou menos conflitos em casa. "
                + "Mantivemos o plano de pausas durante a semana de provas.");
        criarAnotacao(pedro.id(), 12, "Atividade lúdica sobre emoções. Pedro conseguiu nomear com mais clareza o que sente "
                + "em situações de frustração. Orientação breve passada à responsável.");
        criarAnotacao(marina.id(), 8, "Trabalhamos limites em relações familiares e a construção de um espaço pessoal de "
                + "descanso. Paciente saiu com uma tarefa simples de autocuidado.");
        criarAnotacao(rafael.id(), 7, "Rafael relatou melhora no sono e retomou caminhadas pela manhã. Seguimos "
                + "acompanhando a sobrecarga no trabalho e combinamos novo encontro online.");

        LOG.info("Dados de demonstração criados: 8 pacientes.");
    }

    private void criarAnotacao(java.util.UUID pacienteId, int diasAtras, String texto) {
        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new IllegalStateException("Paciente do seed não encontrado."));
        Instant criadaEm = Instant.now(clock).minus(diasAtras, ChronoUnit.DAYS);
        anotacaoRepository.save(new Anotacao(paciente, texto, criadaEm));
    }

    private LocalDate nascimentoParaIdade(int idade) {
        return LocalDate.now(clock)
                .minusYears(idade)
                .minusMonths(MESES_APOS_NASCIMENTO);
    }

    private LocalDate nascimentoResponsavel(int idade) {
        return LocalDate.now(clock)
                .minusYears(idade)
                .minusDays(DIAS_NO_ANO / 2L);
    }

    private PacienteRequest pacienteAdultoAna() {
        return new PacienteRequest(
                "Ana Beatriz Ferreira",
                "018.464.112-89",
                "12.345.678-9",
                nascimentoParaIdade(34),
                "Rua das Acácias, 120 — Jardim Paulista, São Paulo/SP",
                "(11) 98765-4321",
                Sexo.FEMININO,
                "ana.ferreira@email.com",
                false,
                null,
                false,
                null,
                Escolaridade.SUPERIOR_COMPLETO,
                "Manejo de ansiedade e rotina de sono.",
                null,
                null);
    }

    private PacienteRequest pacienteMenorLucas() {
        ResponsavelRequest responsavel = new ResponsavelRequest(
                "Márcia Moreira",
                "227.246.683-40",
                "23.456.789-0",
                nascimentoResponsavel(42),
                "Avenida Brasil, 455 — Centro, Campinas/SP",
                "(11) 99123-4567",
                Sexo.FEMININO,
                "marcia.moreira@email.com");
        return new PacienteRequest(
                "Lucas Moreira",
                "034.712.488-70",
                "34.567.890-1",
                nascimentoParaIdade(16),
                "Avenida Brasil, 455 — Centro, Campinas/SP",
                "(11) 99123-4567",
                Sexo.MASCULINO,
                "lucas.moreira@email.com",
                true,
                "Acompanhamento com psiquiatra a cada dois meses.",
                true,
                "Sertralina 50 mg, uma vez ao dia, conforme prescrição.",
                Escolaridade.MEDIO_INCOMPLETO,
                "Ansiedade escolar e organização dos estudos.",
                responsavel,
                null);
    }

    private PacienteRequest pacienteAdultoCarlos() {
        return new PacienteRequest(
                "Carlos Eduardo Lima",
                "367.921.348-48",
                "45.678.901-2",
                nascimentoParaIdade(45),
                "Rua Sete de Setembro, 88 — Vila Nova, Santos/SP",
                "(11) 99456-7890",
                Sexo.MASCULINO,
                "carlos.lima@email.com",
                false,
                null,
                false,
                null,
                Escolaridade.MEDIO_COMPLETO,
                "Acompanhamento mensal opcional após alta.",
                null,
                null);
    }

    private PacienteRequest pacienteAdultoJuliana() {
        return new PacienteRequest(
                "Juliana Souza",
                "029.418.526-70",
                "56.789.012-3",
                nascimentoParaIdade(29),
                "Rua dos Ipês, 32 — Boa Vista, Curitiba/PR",
                "(11) 99333-4444",
                Sexo.FEMININO,
                "juliana.souza@email.com",
                false,
                null,
                false,
                null,
                Escolaridade.SUPERIOR_COMPLETO,
                "Transição de carreira e construção de novos projetos.",
                null,
                null);
    }

    private PacienteRequest pacienteMenorPedro() {
        ResponsavelRequest responsavel = new ResponsavelRequest(
                "Renata Alves",
                "181.147.812-38",
                "67.890.123-4",
                nascimentoResponsavel(39),
                "Rua das Palmeiras, 210 — Jardim Aurora, São Paulo/SP",
                "(11) 99555-6666",
                Sexo.FEMININO,
                "renata.alves@email.com");
        return new PacienteRequest(
                "Pedro Henrique Alves",
                "542.957.820-76",
                "78.901.234-5",
                nascimentoParaIdade(9),
                "Rua das Palmeiras, 210 — Jardim Aurora, São Paulo/SP",
                "(11) 99555-6666",
                Sexo.MASCULINO,
                "renata.alves@email.com",
                true,
                "Acompanhamento pediátrico anual.",
                false,
                null,
                Escolaridade.FUNDAMENTAL_INCOMPLETO,
                "Atendimento lúdico e manejo de frustração.",
                responsavel,
                null);
    }

    private PacienteRequest pacienteAdultoMarina() {
        return new PacienteRequest(
                "Marina Costa",
                "703.857.565-18",
                "89.012.345-6",
                nascimentoParaIdade(38),
                "Alameda Verde, 17 — Jardim Europa, São Paulo/SP",
                "(11) 99666-7777",
                Sexo.FEMININO,
                "marina.costa@email.com",
                false,
                null,
                false,
                null,
                Escolaridade.POS_GRADUACAO,
                "Autoestima e relações familiares.",
                null,
                null);
    }

    private PacienteRequest pacienteAdultoRafael() {
        return new PacienteRequest(
                "Rafael Nunes",
                "020.787.323-20",
                "90.123.456-7",
                nascimentoParaIdade(52),
                "Rua Harmonia, 301 — Vila Madalena, São Paulo/SP",
                "(11) 99777-8888",
                Sexo.MASCULINO,
                "rafael.nunes@email.com",
                true,
                "Acompanhamento clínico semestral.",
                true,
                "Losartana 50 mg, uso contínuo, conforme prescrição.",
                Escolaridade.SUPERIOR_COMPLETO,
                "Sobrecarga no trabalho e prevenção de burnout.",
                null,
                null);
    }

    private PacienteRequest pacienteMenorSofia() {
        ResponsavelRequest responsavel = new ResponsavelRequest(
                "Paulo Martins",
                "208.810.980-35",
                "01.234.567-8",
                nascimentoResponsavel(45),
                "Rua Bela Vista, 64 — Centro, Sorocaba/SP",
                "(11) 99888-9999",
                Sexo.MASCULINO,
                "paulo.martins@email.com");
        return new PacienteRequest(
                "Sofia Martins",
                "844.456.960-72",
                "11.222.333-4",
                nascimentoParaIdade(17),
                "Rua Bela Vista, 64 — Centro, Sorocaba/SP",
                "(11) 99888-9999",
                Sexo.FEMININO,
                "sofia.martins@email.com",
                false,
                null,
                false,
                null,
                Escolaridade.MEDIO_COMPLETO,
                "Preparação para o vestibular e ansiedade.",
                responsavel,
                null);
    }
}
