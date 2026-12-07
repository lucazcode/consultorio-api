package br.com.consultorio.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.consultorio.anotacao.AnotacaoRepository;
import br.com.consultorio.common.constantes.ApiConstants;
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
import java.util.List;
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
import org.springframework.test.web.servlet.ResultActions;

/**
 * Cobre o menu Questionários (modelos) e a aplicação/exclusão de questionários em um paciente.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(PostgresContainerConfig.class)
class QuestionarioControllerIT {

    private static final String EMAIL = "teste@consultorio.test";
    private static final String EMAIL_OUTRO = "outra@consultorio.test";
    private static final String SENHA = "Senha@123";
    private static final String CPF = "018.464.112-89";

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
    private String tokenOutro;

    @BeforeEach
    void configurar() throws Exception {
        questionarioAplicadoRepository.deleteAll();
        questionarioRepository.deleteAll();
        anotacaoRepository.deleteAll();
        responsavelRepository.deleteAll();
        pacienteRepository.deleteAll();
        profissionalRepository.deleteAll();

        profissionalRepository.saveAndFlush(new Profissional(
                "Dra. Helena Prado", EMAIL, passwordEncoder.encode(SENHA), Instant.now()));
        profissionalRepository.saveAndFlush(new Profissional(
                "Dr. Outro", EMAIL_OUTRO, passwordEncoder.encode(SENHA), Instant.now()));
        token = login(EMAIL);
        tokenOutro = login(EMAIL_OUTRO);
    }

    @Test
    void deveExigirAutenticacaoNosModelos() throws Exception {
        mockMvc.perform(get(ApiConstants.QUESTIONARIOS_MODELOS))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveCriarListarEBuscarQuestionarioComTresTiposDePergunta() throws Exception {
        mockMvc.perform(get(ApiConstants.QUESTIONARIOS_MODELOS).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        JsonNode criado = criarModeloCompleto();

        mockMvc.perform(get(ApiConstants.QUESTIONARIOS_MODELOS).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Triagem inicial"))
                .andExpect(jsonPath("$[0].totalPerguntas").value(3));

        mockMvc.perform(get(ApiConstants.QUESTIONARIOS_MODELOS + "/" + criado.get("id").asText())
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Primeira conversa"))
                .andExpect(jsonPath("$.perguntas.length()").value(3))
                .andExpect(jsonPath("$.perguntas[0].tipo").value("TEXTO"))
                .andExpect(jsonPath("$.perguntas[0].obrigatoria").value(true))
                .andExpect(jsonPath("$.perguntas[0].opcoes").isEmpty())
                .andExpect(jsonPath("$.perguntas[1].tipo").value("MULTIPLA_ESCOLHA"))
                .andExpect(jsonPath("$.perguntas[1].opcoes[0]").value("Ótimo"))
                .andExpect(jsonPath("$.perguntas[1].opcoes[2]").value("Ruim"))
                .andExpect(jsonPath("$.perguntas[2].tipo").value("CAIXAS_SELECAO"))
                .andExpect(jsonPath("$.perguntas[2].obrigatoria").value(false));
    }

    @Test
    void deveRejeitarQuestionarioInvalido() throws Exception {
        Map<String, Object> semPerguntas = new LinkedHashMap<>();
        semPerguntas.put("titulo", "Vazio");
        semPerguntas.put("perguntas", List.of());
        postModelo(semPerguntas).andExpect(status().isBadRequest());

        postModelo(modelo("Alternativa única", List.of(
                pergunta("Humor", "MULTIPLA_ESCOLHA", true, List.of("Bom")))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("perguntas[0].opcoes"));

        postModelo(modelo("Repetidas", List.of(
                pergunta("Humor", "CAIXAS_SELECAO", false, List.of("Bom", " bom ")))))
                .andExpect(status().isBadRequest());

        postModelo(modelo("Sem enunciado", List.of(pergunta(" ", "TEXTO", false, null))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get(ApiConstants.QUESTIONARIOS_MODELOS).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void deveIsolarModelosPorProfissional() throws Exception {
        String id = criarModeloCompleto().get("id").asText();

        mockMvc.perform(get(ApiConstants.QUESTIONARIOS_MODELOS).header(HttpHeaders.AUTHORIZATION, bearer(tokenOutro)))
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get(ApiConstants.QUESTIONARIOS_MODELOS + "/" + id)
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenOutro)))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete(ApiConstants.QUESTIONARIOS_MODELOS + "/" + id)
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenOutro)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveExcluirQuestionarioCriado() throws Exception {
        String id = criarModeloCompleto().get("id").asText();

        mockMvc.perform(delete(ApiConstants.QUESTIONARIOS_MODELOS + "/" + id)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNoContent());
        mockMvc.perform(get(ApiConstants.QUESTIONARIOS_MODELOS + "/" + id)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveAplicarQuestionarioAoPacienteComRespostas() throws Exception {
        JsonNode modelo = criarModeloCompleto();
        String pacienteId = criarPaciente();

        postAplicar(pacienteId, aplicacao(modelo,
                resposta(modelo, 0, "  Preciso de ajuda com o sono  ", null),
                resposta(modelo, 1, null, List.of("Regular")),
                resposta(modelo, 2, null, List.of("Dor de cabeça", "Cansaço"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Triagem inicial"))
                .andExpect(jsonPath("$.questionarioId").value(modelo.get("id").asText()))
                .andExpect(jsonPath("$.aplicadoEm").isNotEmpty())
                .andExpect(jsonPath("$.respostas[0].texto").value("Preciso de ajuda com o sono"))
                .andExpect(jsonPath("$.respostas[1].opcoesSelecionadas[0]").value("Regular"))
                .andExpect(jsonPath("$.respostas[2].opcoesSelecionadas.length()").value(2))
                .andExpect(jsonPath("$.respostas[2].opcoes.length()").value(3));

        mockMvc.perform(get(urlAplicados(pacienteId)).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].respostas.length()").value(3));

        mockMvc.perform(get(ApiConstants.PACIENTES + "/" + pacienteId).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questionarios.length()").value(1))
                .andExpect(jsonPath("$.questionarios[0].titulo").value("Triagem inicial"));
    }

    @Test
    void deveValidarRespostasContraOModelo() throws Exception {
        JsonNode modelo = criarModeloCompleto();
        String pacienteId = criarPaciente();

        // pergunta obrigatória sem resposta
        postAplicar(pacienteId, aplicacao(modelo, resposta(modelo, 1, null, List.of("Ótimo"))))
                .andExpect(status().isBadRequest());

        // múltipla escolha com duas alternativas
        postAplicar(pacienteId, aplicacao(modelo,
                resposta(modelo, 0, "ok", null),
                resposta(modelo, 1, null, List.of("Ótimo", "Ruim"))))
                .andExpect(status().isBadRequest());

        // alternativa que não existe na pergunta
        postAplicar(pacienteId, aplicacao(modelo,
                resposta(modelo, 0, "ok", null),
                resposta(modelo, 1, null, List.of("Inexistente"))))
                .andExpect(status().isBadRequest());

        // texto em pergunta de escolha
        postAplicar(pacienteId, aplicacao(modelo,
                resposta(modelo, 0, "ok", null),
                resposta(modelo, 1, "texto solto", null)))
                .andExpect(status().isBadRequest());

        // pergunta que não pertence ao modelo
        Map<String, Object> estranha = new LinkedHashMap<>();
        estranha.put("perguntaId", "00000000-0000-0000-0000-000000000000");
        estranha.put("texto", "x");
        postAplicar(pacienteId, aplicacao(modelo, resposta(modelo, 0, "ok", null), estranha))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get(urlAplicados(pacienteId)).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void naoDeveAplicarModeloDeOutroProfissionalNemInexistente() throws Exception {
        JsonNode modelo = criarModeloCompleto();
        String pacienteId = criarPaciente();

        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("questionarioId", modelo.get("id").asText());
        corpo.put("respostas", List.of());
        mockMvc.perform(post(urlAplicados(pacienteId))
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenOutro))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(corpo)))
                .andExpect(status().isNotFound());

        corpo.put("questionarioId", "00000000-0000-0000-0000-000000000000");
        postAplicar(pacienteId, corpo).andExpect(status().isNotFound());
    }

    @Test
    void naoDevePermitirCriarQuestionarioDentroDoPaciente() throws Exception {
        String pacienteId = criarPaciente();
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("titulo", "Criado direto no paciente");
        corpo.put("conteudo", "texto");
        postAplicar(pacienteId, corpo).andExpect(status().isBadRequest());
    }

    @Test
    void devePreservarQuestionarioAplicadoQuandoOModeloForExcluido() throws Exception {
        JsonNode modelo = criarModeloCompleto();
        String pacienteId = criarPaciente();
        postAplicar(pacienteId, aplicacao(modelo, resposta(modelo, 0, "ok", null)))
                .andExpect(status().isCreated());

        mockMvc.perform(delete(ApiConstants.QUESTIONARIOS_MODELOS + "/" + modelo.get("id").asText())
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(urlAplicados(pacienteId)).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Triagem inicial"))
                .andExpect(jsonPath("$[0].questionarioId").isEmpty())
                .andExpect(jsonPath("$[0].respostas.length()").value(3))
                .andExpect(jsonPath("$[0].respostas[1].opcoes[1]").value("Regular"));
    }

    @Test
    void deveExcluirQuestionarioAplicado() throws Exception {
        JsonNode modelo = criarModeloCompleto();
        String pacienteId = criarPaciente();
        MvcResult aplicado = postAplicar(pacienteId, aplicacao(modelo, resposta(modelo, 0, "ok", null)))
                .andExpect(status().isCreated())
                .andReturn();
        String aplicadoId = objectMapper.readTree(aplicado.getResponse().getContentAsString()).get("id").asText();
        String url = urlAplicados(pacienteId) + "/" + aplicadoId;

        mockMvc.perform(get(url).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk());

        mockMvc.perform(delete(url).header(HttpHeaders.AUTHORIZATION, bearer(tokenOutro)))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(url).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNoContent());
        mockMvc.perform(get(url).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNotFound());
        mockMvc.perform(get(urlAplicados(pacienteId)).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(jsonPath("$").isEmpty());

        // o modelo continua disponível para novas aplicações
        mockMvc.perform(get(ApiConstants.QUESTIONARIOS_MODELOS + "/" + modelo.get("id").asText())
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk());
    }

    // ---- helpers ----

    private JsonNode criarModeloCompleto() throws Exception {
        Map<String, Object> corpo = modelo("Triagem inicial", List.of(
                pergunta("Como você chegou até aqui?", "TEXTO", true, null),
                pergunta("Como está o seu humor?", "MULTIPLA_ESCOLHA", true, List.of("Ótimo", "Regular", "Ruim")),
                pergunta("Sintomas recentes", "CAIXAS_SELECAO", false,
                        List.of("Dor de cabeça", "Cansaço", "Insônia"))));
        corpo.put("descricao", "Primeira conversa");
        MvcResult resultado = postModelo(corpo).andExpect(status().isCreated()).andReturn();
        return objectMapper.readTree(resultado.getResponse().getContentAsString());
    }

    private ResultActions postModelo(Map<String, Object> corpo) throws Exception {
        return mockMvc.perform(post(ApiConstants.QUESTIONARIOS_MODELOS)
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(corpo)));
    }

    private ResultActions postAplicar(
            String pacienteId, Map<String, Object> corpo) throws Exception {
        return mockMvc.perform(post(urlAplicados(pacienteId))
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(corpo)));
    }

    private Map<String, Object> modelo(String titulo, List<Map<String, Object>> perguntas) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("titulo", titulo);
        corpo.put("perguntas", perguntas);
        return corpo;
    }

    private Map<String, Object> pergunta(String enunciado, String tipo, boolean obrigatoria, List<String> opcoes) {
        Map<String, Object> pergunta = new LinkedHashMap<>();
        pergunta.put("enunciado", enunciado);
        pergunta.put("tipo", tipo);
        pergunta.put("obrigatoria", obrigatoria);
        pergunta.put("opcoes", opcoes);
        return pergunta;
    }

    @SafeVarargs
    private Map<String, Object> aplicacao(JsonNode modelo, Map<String, Object>... respostas) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("questionarioId", modelo.get("id").asText());
        corpo.put("respostas", List.of(respostas));
        return corpo;
    }

    private Map<String, Object> resposta(JsonNode modelo, int indicePergunta, String texto, List<String> opcoes) {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("perguntaId", modelo.get("perguntas").get(indicePergunta).get("id").asText());
        resposta.put("texto", texto);
        resposta.put("opcoesSelecionadas", opcoes);
        return resposta;
    }

    private String criarPaciente() throws Exception {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("nome", "Ana Beatriz Ferreira");
        payload.put("cpf", CPF);
        payload.put("rg", "12.345.678-9");
        payload.put("dataNascimento", LocalDate.now().minusYears(30).toString());
        payload.put("endereco", "Rua A, 1 — Centro, São Paulo/SP");
        payload.put("telefone", "(11) 98765-4321");
        payload.put("sexo", "FEMININO");
        payload.put("email", "ana.ferreira@email.com");
        payload.put("passaPorMedico", false);
        payload.put("tomaMedicacao", false);
        payload.put("escolaridade", "SUPERIOR_COMPLETO");
        payload.put("motivoConsulta", "Manejo de ansiedade.");
        MvcResult resultado = mockMvc.perform(post(ApiConstants.PACIENTES)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(resultado.getResponse().getContentAsString()).get("id").asText();
    }

    private String urlAplicados(String pacienteId) {
        return ApiConstants.PACIENTES + "/" + pacienteId + ApiConstants.QUESTIONARIOS;
    }

    private String login(String email) throws Exception {
        MvcResult resultado = mockMvc.perform(post(ApiConstants.AUTH + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "senha", SENHA))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(resultado.getResponse().getContentAsString()).get("token").asText();
    }

    private String bearer(String tokenUsado) {
        return "Bearer " + tokenUsado;
    }
}
