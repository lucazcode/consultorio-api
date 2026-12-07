package br.com.consultorio.api;

import static org.assertj.core.api.Assertions.assertThat;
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
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(PostgresContainerConfig.class)
class AuthControllerIT {

    private static final String EMAIL = "auth@consultorio.test";
    private static final String SENHA = "Senha@123";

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

    @BeforeEach
    void configurar() {
        anotacaoRepository.deleteAll();
        questionarioAplicadoRepository.deleteAll();
        questionarioRepository.deleteAll();
        responsavelRepository.deleteAll();
        pacienteRepository.deleteAll();
        profissionalRepository.deleteAll();
        profissionalRepository.saveAndFlush(new Profissional(
                "Dra. Helena Prado", EMAIL, passwordEncoder.encode(SENHA), Instant.now()));
    }

    @Test
    void deveAutenticarComCredenciaisValidas() throws Exception {
        MvcResult resultado = mockMvc.perform(post(ApiConstants.AUTH + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", EMAIL, "senha", SENHA))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.expiraEm").isNotEmpty())
                .andExpect(jsonPath("$.profissional.email").value(EMAIL))
                .andReturn();

        String corpo = resultado.getResponse().getContentAsString();
        assertThat(corpo).doesNotContain("senha");
    }

    @Test
    void deveRetornar401ComSenhaInvalidaSemRevelarExistencia() throws Exception {
        mockMvc.perform(post(ApiConstants.AUTH + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", EMAIL, "senha", "senha-errada"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Credenciais inválidas."));
    }

    @Test
    void deveRetornarMesmaMensagemParaEmailInexistente() throws Exception {
        mockMvc.perform(post(ApiConstants.AUTH + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", "nao-existe@consultorio.test", "senha", SENHA))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Credenciais inválidas."));
    }

    @Test
    void deveRetornar400SemEmailESenha() throws Exception {
        mockMvc.perform(post(ApiConstants.AUTH + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.erros.length()").value(2));
    }

    @Test
    void deveExporHealthSemAutenticacao() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void deveExporOpenApiNoPerfilDeTeste() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").isNotEmpty());
    }

    private String json(Object valor) throws Exception {
        return objectMapper.writeValueAsString(valor);
    }
}
