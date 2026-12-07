package br.com.consultorio.paciente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import br.com.consultorio.anotacao.AnotacaoMapper;
import br.com.consultorio.common.exception.ConflitoException;
import br.com.consultorio.common.exception.RecursoNaoEncontradoException;
import br.com.consultorio.common.exception.RegraNegocioException;
import br.com.consultorio.paciente.dto.PacienteRequest;
import br.com.consultorio.paciente.dto.PacienteResponse;
import br.com.consultorio.profissional.Profissional;
import br.com.consultorio.profissional.ProfissionalRepository;
import br.com.consultorio.questionario.aplicado.QuestionarioAplicadoMapper;
import br.com.consultorio.responsavel.ResponsavelMapper;
import br.com.consultorio.responsavel.dto.ResponsavelRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class PacienteServiceTest {

    private static final String CPF_ADULTO = "01846411289";
    private static final String CPF_MENOR = "03471248870";
    private static final String CPF_RESPONSAVEL = "22724668340";
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-05-10T12:00:00Z"), ZoneOffset.UTC);

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private ProfissionalRepository profissionalRepository;

    private PacienteService service;
    private Profissional profissional;
    private UUID profissionalId;

    @BeforeEach
    void configurar() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        PacienteNormalizador normalizador = new PacienteNormalizador(validator, CLOCK);
        PacienteMapper mapper = new PacienteMapper(
                new ResponsavelMapper(),
                new AnotacaoMapper(),
                new QuestionarioAplicadoMapper(),
                CLOCK);
        service = new PacienteService(pacienteRepository, profissionalRepository, normalizador, mapper);

        profissional = new Profissional("Dra. Helena", "helena@teste.com", "hash", Instant.now(CLOCK));
        profissionalId = UUID.randomUUID();
        ReflectionTestUtils.setField(profissional, "id", profissionalId);
    }

    @Test
    void deveCriarPacienteAdultoIgnorandoResponsavel() {
        PacienteRequest request = adulto("Ana Beatriz Ferreira", CPF_ADULTO,
                new ResponsavelRequest(null, null, null, null, null, null, null, null));
        when(profissionalRepository.findById(profissionalId)).thenReturn(Optional.of(profissional));
        when(pacienteRepository.existsByProfissionalIdAndCpf(profissionalId, CPF_ADULTO)).thenReturn(false);
        when(pacienteRepository.saveAndFlush(any(Paciente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PacienteResponse response = service.criar(profissionalId, request);

        assertThat(response.cpf()).isEqualTo(CPF_ADULTO);
        assertThat(response.menorDeIdade()).isFalse();
        assertThat(response.responsavel()).isNull();
        assertThat(response.anotacoes()).isEmpty();
        assertThat(response.questionarios()).isEmpty();
    }

    @Test
    void deveCriarMenorComResponsavelValido() {
        PacienteRequest request = menor("Lucas Moreira", CPF_MENOR, responsavel(40));
        when(profissionalRepository.findById(profissionalId)).thenReturn(Optional.of(profissional));
        when(pacienteRepository.existsByProfissionalIdAndCpf(profissionalId, CPF_MENOR)).thenReturn(false);
        when(pacienteRepository.saveAndFlush(any(Paciente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PacienteResponse response = service.criar(profissionalId, request);

        assertThat(response.menorDeIdade()).isTrue();
        assertThat(response.responsavel()).isNotNull();
        assertThat(response.responsavel().cpf()).isEqualTo(CPF_RESPONSAVEL);
    }

    @Test
    void deveRejeitarMenorSemResponsavel() {
        PacienteRequest request = menor("Lucas Moreira", CPF_MENOR, null);
        when(profissionalRepository.findById(profissionalId)).thenReturn(Optional.of(profissional));

        assertThatThrownBy(() -> service.criar(profissionalId, request))
                .isInstanceOfSatisfying(RegraNegocioException.class, ex ->
                        assertThat(ex.getErros())
                                .anySatisfy(erro -> assertThat(erro.campo()).isEqualTo("responsavel")));
    }

    @Test
    void deveRejeitarResponsavelMenorDeIdade() {
        PacienteRequest request = menor("Lucas Moreira", CPF_MENOR, responsavel(16));
        when(profissionalRepository.findById(profissionalId)).thenReturn(Optional.of(profissional));

        assertThatThrownBy(() -> service.criar(profissionalId, request))
                .isInstanceOfSatisfying(RegraNegocioException.class, ex ->
                        assertThat(ex.getErros())
                                .anySatisfy(erro -> {
                                    assertThat(erro.campo()).isEqualTo("responsavel.dataNascimento");
                                    assertThat(erro.mensagem()).contains("maior de idade");
                                }));
    }

    @Test
    void deveRejeitarCpfDuplicadoNoMesmoProfissional() {
        PacienteRequest request = adulto("Ana Beatriz Ferreira", CPF_ADULTO, null);
        when(profissionalRepository.findById(profissionalId)).thenReturn(Optional.of(profissional));
        when(pacienteRepository.existsByProfissionalIdAndCpf(profissionalId, CPF_ADULTO)).thenReturn(true);

        assertThatThrownBy(() -> service.criar(profissionalId, request))
                .isInstanceOf(ConflitoException.class)
                .hasMessageContaining("CPF");
    }

    @Test
    void deveRejeitarMedicacaoSemDetalhes() {
        PacienteRequest request = new PacienteRequest(
                "Ana Beatriz Ferreira", CPF_ADULTO, null, nascimento(30), "Rua A", "11987654321",
                Sexo.FEMININO, "ana@teste.com", false, null, true, "   ", Escolaridade.SUPERIOR_COMPLETO,
                null, null, null);
        when(profissionalRepository.findById(profissionalId)).thenReturn(Optional.of(profissional));

        assertThatThrownBy(() -> service.criar(profissionalId, request))
                .isInstanceOfSatisfying(RegraNegocioException.class, ex ->
                        assertThat(ex.getErros())
                                .anySatisfy(erro -> assertThat(erro.campo()).isEqualTo("detalhesMedicacao")));
    }

    @Test
    void deveRetornarNaoEncontradoQuandoPacienteNaoPertenceAoProfissional() {
        UUID pacienteId = UUID.randomUUID();
        when(pacienteRepository.buscarCompletoPorIdEProfissional(pacienteId, profissionalId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(pacienteId, profissionalId))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("não encontrado");
    }

    @Test
    void deveRemoverResponsavelQuandoPacientePassaASerAdulto() {
        Paciente paciente = criarEntidadeMenor();
        assertThat(paciente.getResponsavel()).isNotNull();

        when(pacienteRepository.buscarCompletoPorIdEProfissional(any(), any()))
                .thenReturn(Optional.of(paciente));
        when(pacienteRepository.existsByProfissionalIdAndCpfAndIdNot(any(), any(), any())).thenReturn(false);
        when(pacienteRepository.saveAndFlush(paciente)).thenReturn(paciente);

        PacienteRequest request = adulto("Lucas Moreira", CPF_MENOR, null);
        service.atualizar(UUID.randomUUID(), profissionalId, request, null);

        assertThat(paciente.getResponsavel()).isNull();
    }

    @Test
    void deveRejeitarVersaoDesatualizada() {
        Paciente paciente = criarEntidadeAdulto();
        when(pacienteRepository.buscarCompletoPorIdEProfissional(any(), any()))
                .thenReturn(Optional.of(paciente));

        PacienteRequest request = new PacienteRequest(
                "Ana Beatriz Ferreira", CPF_ADULTO, null, nascimento(30), "Rua A", "11987654321",
                Sexo.FEMININO, "ana@teste.com", false, null, false, null, Escolaridade.SUPERIOR_COMPLETO,
                null, null, 1L);

        assertThatThrownBy(() -> service.atualizar(UUID.randomUUID(), profissionalId, request, null))
                .isInstanceOf(ConflitoException.class)
                .hasMessageContaining("alterado");
    }

    @Test
    void deveAtualizarComVersaoAtual() {
        Paciente paciente = criarEntidadeAdulto();
        when(pacienteRepository.buscarCompletoPorIdEProfissional(any(), any()))
                .thenReturn(Optional.of(paciente));
        when(pacienteRepository.existsByProfissionalIdAndCpfAndIdNot(any(), any(), any())).thenReturn(false);
        when(pacienteRepository.saveAndFlush(paciente)).thenReturn(paciente);

        PacienteRequest request = new PacienteRequest(
                "Ana Beatriz Ferreira Silva", CPF_ADULTO, null, nascimento(30), "Rua B", "11987654321",
                Sexo.FEMININO, "ana@teste.com", false, null, false, null, Escolaridade.SUPERIOR_COMPLETO,
                null, null, 0L);

        PacienteResponse response = service.atualizar(UUID.randomUUID(), profissionalId, request, null);

        assertThat(response.nome()).isEqualTo("Ana Beatriz Ferreira Silva");
        assertThat(response.endereco()).isEqualTo("Rua B");
    }

    private Paciente criarEntidadeMenor() {
        PacienteRequest request = menor("Lucas Moreira", CPF_MENOR, responsavel(40));
        PacienteNormalizador normalizador = new PacienteNormalizador(
                Validation.buildDefaultValidatorFactory().getValidator(), CLOCK);
        PacienteMapper mapper = new PacienteMapper(
                new ResponsavelMapper(), new AnotacaoMapper(), new QuestionarioAplicadoMapper(), CLOCK);
        return mapper.paraEntidade(normalizador.normalizar(request), profissional);
    }

    private Paciente criarEntidadeAdulto() {
        PacienteRequest request = adulto("Ana Beatriz Ferreira", CPF_ADULTO, null);
        PacienteNormalizador normalizador = new PacienteNormalizador(
                Validation.buildDefaultValidatorFactory().getValidator(), CLOCK);
        PacienteMapper mapper = new PacienteMapper(
                new ResponsavelMapper(), new AnotacaoMapper(), new QuestionarioAplicadoMapper(), CLOCK);
        return mapper.paraEntidade(normalizador.normalizar(request), profissional);
    }

    private PacienteRequest adulto(String nome, String cpf, ResponsavelRequest responsavel) {
        return new PacienteRequest(
                nome, cpf, "12.345.678-9", nascimento(30), "Rua A, 1", "(11) 98765-4321",
                Sexo.FEMININO, "ana@teste.com", false, null, false, null,
                Escolaridade.SUPERIOR_COMPLETO, "Motivo", responsavel, null);
    }

    private PacienteRequest menor(String nome, String cpf, ResponsavelRequest responsavel) {
        return new PacienteRequest(
                nome, cpf, "34.567.890-1", nascimento(10), "Rua B, 2", "(11) 99123-4567",
                Sexo.MASCULINO, "lucas@teste.com", false, null, false, null,
                Escolaridade.MEDIO_INCOMPLETO, "Motivo", responsavel, null);
    }

    private ResponsavelRequest responsavel(int idade) {
        return new ResponsavelRequest(
                "Márcia Moreira", CPF_RESPONSAVEL, "23.456.789-0", nascimento(idade),
                "Rua B, 2", "(11) 99123-4567", Sexo.FEMININO, "marcia@teste.com");
    }

    private LocalDate nascimento(int idade) {
        return LocalDate.now(CLOCK).minusYears(idade).minusMonths(1);
    }
}
