package br.com.consultorio.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.consultorio.anotacao.Anotacao;
import br.com.consultorio.anotacao.AnotacaoRepository;
import br.com.consultorio.common.constantes.ApiConstants;
import br.com.consultorio.paciente.Paciente;
import br.com.consultorio.paciente.PacienteRepository;
import br.com.consultorio.profissional.Profissional;
import br.com.consultorio.profissional.ProfissionalRepository;
import br.com.consultorio.questionario.QuestionarioRepository;
import br.com.consultorio.questionario.aplicado.QuestionarioAplicadoRepository;
import br.com.consultorio.responsavel.ResponsavelRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(PostgresContainerConfig.class)
class PacienteControllerIT {

    private static final String EMAIL = "teste@consultorio.test";
    private static final String SENHA = "Senha@123";
    private static final String CPF_ADULTO = "018.464.112-89";
    private static final String CPF_MENOR = "034.712.488-70";
    private static final String CPF_RESPONSAVEL = "227.246.683-40";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProfissionalRepository profissionalRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private ResponsavelRepository responsavelRepository;

    @Autowired
    private AnotacaoRepository anotacaoRepository;

    @Autowired
    private QuestionarioRepository questionarioRepository;

    @Autowired
    private QuestionarioAplicadoRepository questionarioAplicadoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String token;

    @BeforeEach
    void configurar() throws Exception {
        anotacaoRepository.deleteAll();
        questionarioAplicadoRepository.deleteAll();
        questionarioRepository.deleteAll();
        responsavelRepository.deleteAll();
        pacienteRepository.deleteAll();
        profissionalRepository.deleteAll();

        profissionalRepository.saveAndFlush(new Profissional(
                "Dra. Helena Prado", EMAIL, passwordEncoder.encode(SENHA), Instant.now()));
        token = login(EMAIL, SENHA);
    }

    @Test
    void deveRetornar401SemToken() throws Exception {
        mockMvc.perform(get(ApiConstants.PACIENTES))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(jsonPath("$.title").value("Não autenticado"))
                .andExpect(jsonPath("$.detail").value("Token de acesso ausente ou inválido."));
    }

    @Test
    void deveCriarPacienteComSucesso() throws Exception {
        MvcResult resultado = mockMvc.perform(post(ApiConstants.PACIENTES)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(pacienteAdulto("Ana Beatriz Ferreira", CPF_ADULTO))))
                .andExpect(status().isCreated())
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.nome").value("Ana Beatriz Ferreira"))
                .andExpect(jsonPath("$.cpf").value("01846411289"))
                .andExpect(jsonPath("$.telefone").value("11987654321"))
                .andExpect(jsonPath("$.menorDeIdade").value(false))
                .andExpect(jsonPath("$.responsavel").doesNotExist())
                .andExpect(jsonPath("$.anotacoes").isEmpty())
                .andExpect(jsonPath("$.questionarios").isEmpty())
                .andExpect(jsonPath("$.versao").value(0))
                .andReturn();

        assertThat(resultado.getResponse().getHeader(HttpHeaders.LOCATION)).contains("/api/v1/pacientes/");
    }

    @Test
    void deveRetornar400ParaCpfInvalido() throws Exception {
        Map<String, Object> payload = pacienteAdulto("Ana Beatriz Ferreira", "111.111.111-11");

        mockMvc.perform(post(ApiConstants.PACIENTES)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.erros[0].campo").value("cpf"));
    }

    @Test
    void deveExigirResponsavelParaMenor() throws Exception {
        Map<String, Object> payload = pacienteMenor("Lucas Moreira", CPF_MENOR);
        payload.put("responsavel", null);

        mockMvc.perform(post(ApiConstants.PACIENTES)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("responsavel"));
    }

    @Test
    void deveIgnorarResponsavelDePacienteAdulto() throws Exception {
        Map<String, Object> payload = pacienteAdulto("Ana Beatriz Ferreira", CPF_ADULTO);
        payload.put("responsavel", Map.of("nome", "Deveria ser ignorado"));

        mockMvc.perform(post(ApiConstants.PACIENTES)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.responsavel").doesNotExist());
    }

    @Test
    void deveRetornar409ParaCpfDuplicado() throws Exception {
        criar(pacienteAdulto("Ana Beatriz Ferreira", CPF_ADULTO), token);

        mockMvc.perform(post(ApiConstants.PACIENTES)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(pacienteAdulto("Outra Ana", CPF_ADULTO))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflito"))
                .andExpect(jsonPath("$.detail").value("Já existe um paciente cadastrado com este CPF."));
    }

    @Test
    void deveRetornar404ParaPacienteDeOutroProfissional() throws Exception {
        String outroEmail = "outro@consultorio.test";
        profissionalRepository.saveAndFlush(new Profissional(
                "Dr. Outro", outroEmail, passwordEncoder.encode(SENHA), Instant.now()));
        String outroToken = login(outroEmail, SENHA);

        MvcResult criado = criar(pacienteAdulto("Paciente de Outro", CPF_ADULTO), outroToken);
        String pacienteId = idDe(criado);

        mockMvc.perform(get(ApiConstants.PACIENTES + "/" + pacienteId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Paciente não encontrado."));
    }

    @Test
    void deveRemoverPacienteDoProprioProfissional() throws Exception {
        MvcResult criado = criar(pacienteAdulto("Ana Beatriz Ferreira", CPF_ADULTO), token);
        String pacienteId = idDe(criado);

        mockMvc.perform(delete(ApiConstants.PACIENTES + "/" + pacienteId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(ApiConstants.PACIENTES + "/" + pacienteId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornar404AoRemoverPacienteDeOutroProfissional() throws Exception {
        String outroEmail = "outro@consultorio.test";
        profissionalRepository.saveAndFlush(new Profissional(
                "Dr. Outro", outroEmail, passwordEncoder.encode(SENHA), Instant.now()));
        String outroToken = login(outroEmail, SENHA);

        MvcResult criado = criar(pacienteAdulto("Paciente de Outro", CPF_ADULTO), outroToken);
        String pacienteId = idDe(criado);

        mockMvc.perform(delete(ApiConstants.PACIENTES + "/" + pacienteId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Paciente não encontrado."));
    }

    @Test
    void deveListarComBuscaEPaginacao() throws Exception {
        criar(pacienteAdulto("Ana Beatriz Ferreira", CPF_ADULTO), token);
        criar(pacienteAdulto("Carlos Eduardo Lima", "367.921.348-48"), token);

        mockMvc.perform(get(ApiConstants.PACIENTES)
                        .param("busca", "ana")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo.length()").value(1))
                .andExpect(jsonPath("$.conteudo[0].nome").value("Ana Beatriz Ferreira"))
                .andExpect(jsonPath("$.totalElementos").value(1));
    }

    @Test
    void deveAtualizarComVersaoEConflitarComVersaoAntiga() throws Exception {
        MvcResult criado = criar(pacienteAdulto("Ana Beatriz Ferreira", CPF_ADULTO), token);
        String pacienteId = idDe(criado);

        Map<String, Object> atualizacao = pacienteAdulto("Ana Beatriz Ferreira Silva", CPF_ADULTO);
        atualizacao.put("versao", 0);

        mockMvc.perform(put(ApiConstants.PACIENTES + "/" + pacienteId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(atualizacao)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana Beatriz Ferreira Silva"))
                .andExpect(jsonPath("$.versao").value(1));

        mockMvc.perform(put(ApiConstants.PACIENTES + "/" + pacienteId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(atualizacao)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "O registro foi alterado por outra pessoa. Recarregue os dados e tente novamente."));
    }

    @Test
    void deveRemoverResponsavelQuandoPacientePassaASerAdulto() throws Exception {
        MvcResult criado = criar(pacienteMenor("Lucas Moreira", CPF_MENOR), token);
        String pacienteId = idDe(criado);

        Map<String, Object> adulto = pacienteAdulto("Lucas Moreira", CPF_MENOR);
        adulto.put("versao", 0);

        mockMvc.perform(put(ApiConstants.PACIENTES + "/" + pacienteId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(adulto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.menorDeIdade").value(false))
                .andExpect(jsonPath("$.responsavel").doesNotExist());
    }

    @Test
    void deveRejeitarMedicacaoSemDetalhes() throws Exception {
        Map<String, Object> payload = pacienteAdulto("Ana Beatriz Ferreira", CPF_ADULTO);
        payload.put("tomaMedicacao", true);
        payload.put("detalhesMedicacao", "  ");

        mockMvc.perform(post(ApiConstants.PACIENTES)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("detalhesMedicacao"));
    }

    @Test
    void deveCriarEListarAnotacoesDaMaisRecenteParaMaisAntiga() throws Exception {
        MvcResult criado = criar(pacienteAdulto("Ana Beatriz Ferreira", CPF_ADULTO), token);
        String pacienteId = idDe(criado);

        mockMvc.perform(post(ApiConstants.PACIENTES + "/" + pacienteId + ApiConstants.ANOTACOES)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("texto", "Anotação criada pela API"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.texto").value("Anotação criada pela API"))
                .andExpect(jsonPath("$.criadaEm").isNotEmpty());

        Paciente paciente = pacienteRepository.findById(java.util.UUID.fromString(pacienteId)).orElseThrow();
        anotacaoRepository.save(new Anotacao(paciente, "Mais antiga", Instant.parse("2026-01-01T10:00:00Z")));
        anotacaoRepository.save(new Anotacao(paciente, "Mais recente", Instant.parse("2026-01-02T10:00:00Z")));

        mockMvc.perform(get(ApiConstants.PACIENTES + "/" + pacienteId + ApiConstants.ANOTACOES)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].texto").value("Anotação criada pela API"))
                .andExpect(jsonPath("$[1].texto").value("Mais recente"))
                .andExpect(jsonPath("$[2].texto").value("Mais antiga"));
    }

    private MvcResult criar(Map<String, Object> payload, String tokenUsado) throws Exception {
        return mockMvc.perform(post(ApiConstants.PACIENTES)
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenUsado))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(payload)))
                .andExpect(status().isCreated())
                .andReturn();
    }

    private String login(String email, String senha) throws Exception {
        MvcResult resultado = mockMvc.perform(post(ApiConstants.AUTH + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "senha", senha))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode corpo = objectMapper.readTree(resultado.getResponse().getContentAsString());
        return corpo.get("token").asText();
    }

    private String idDe(MvcResult resultado) throws Exception {
        JsonNode corpo = objectMapper.readTree(resultado.getResponse().getContentAsString());
        return corpo.get("id").asText();
    }

    private String json(Object valor) throws Exception {
        return objectMapper.writeValueAsString(valor);
    }

    private String bearer(String tokenUsado) {
        return "Bearer " + tokenUsado;
    }

    private Map<String, Object> pacienteAdulto(String nome, String cpf) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("nome", nome);
        payload.put("cpf", cpf);
        payload.put("rg", "12.345.678-9");
        payload.put("dataNascimento", LocalDate.now().minusYears(30).toString());
        payload.put("endereco", "Rua A, 1 — Centro, São Paulo/SP");
        payload.put("telefone", "(11) 98765-4321");
        payload.put("sexo", "FEMININO");
        payload.put("email", "ana.ferreira@email.com");
        payload.put("passaPorMedico", false);
        payload.put("detalhesMedico", null);
        payload.put("tomaMedicacao", false);
        payload.put("detalhesMedicacao", null);
        payload.put("escolaridade", "SUPERIOR_COMPLETO");
        payload.put("motivoConsulta", "Manejo de ansiedade.");
        payload.put("responsavel", null);
        payload.put("versao", null);
        return payload;
    }

    private Map<String, Object> pacienteMenor(String nome, String cpf) {
        Map<String, Object> responsavel = new LinkedHashMap<>();
        responsavel.put("nome", "Márcia Moreira");
        responsavel.put("cpf", CPF_RESPONSAVEL);
        responsavel.put("rg", "23.456.789-0");
        responsavel.put("dataNascimento", LocalDate.now().minusYears(40).toString());
        responsavel.put("endereco", "Rua B, 2 — Centro, Campinas/SP");
        responsavel.put("telefone", "(11) 99123-4567");
        responsavel.put("sexo", "FEMININO");
        responsavel.put("email", "marcia.moreira@email.com");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("nome", nome);
        payload.put("cpf", cpf);
        payload.put("rg", "34.567.890-1");
        payload.put("dataNascimento", LocalDate.now().minusYears(10).toString());
        payload.put("endereco", "Rua B, 2 — Centro, Campinas/SP");
        payload.put("telefone", "(11) 99123-4567");
        payload.put("sexo", "MASCULINO");
        payload.put("email", "lucas.moreira@email.com");
        payload.put("passaPorMedico", false);
        payload.put("detalhesMedico", null);
        payload.put("tomaMedicacao", false);
        payload.put("detalhesMedicacao", null);
        payload.put("escolaridade", "MEDIO_INCOMPLETO");
        payload.put("motivoConsulta", "Ansiedade escolar.");
        payload.put("responsavel", responsavel);
        payload.put("versao", null);
        return payload;
    }
}
