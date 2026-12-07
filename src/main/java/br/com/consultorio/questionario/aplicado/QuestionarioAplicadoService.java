package br.com.consultorio.questionario.aplicado;

import br.com.consultorio.common.constantes.MensagensErro;
import br.com.consultorio.common.exception.CampoErro;
import br.com.consultorio.common.exception.RecursoNaoEncontradoException;
import br.com.consultorio.common.exception.RegraNegocioException;
import br.com.consultorio.common.util.TextoUtils;
import br.com.consultorio.paciente.Paciente;
import br.com.consultorio.paciente.PacienteService;
import br.com.consultorio.questionario.Pergunta;
import br.com.consultorio.questionario.Questionario;
import br.com.consultorio.questionario.QuestionarioService;
import br.com.consultorio.questionario.TipoPergunta;
import br.com.consultorio.questionario.aplicado.dto.AplicarQuestionarioRequest;
import br.com.consultorio.questionario.aplicado.dto.QuestionarioAplicadoResponse;
import br.com.consultorio.questionario.aplicado.dto.RespostaRequest;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Aplicação de modelos de questionário a pacientes. Um questionário aplicado nunca é criado do
 * zero: parte de um modelo existente do mesmo profissional, copia suas perguntas e valida as
 * respostas contra o tipo de cada pergunta.
 */
@Service
public class QuestionarioAplicadoService {

    private static final Logger LOG = LoggerFactory.getLogger(QuestionarioAplicadoService.class);

    private final QuestionarioAplicadoRepository aplicadoRepository;
    private final PacienteService pacienteService;
    private final QuestionarioService questionarioService;
    private final QuestionarioAplicadoMapper mapper;
    private final Clock clock;

    public QuestionarioAplicadoService(
            QuestionarioAplicadoRepository aplicadoRepository,
            PacienteService pacienteService,
            QuestionarioService questionarioService,
            QuestionarioAplicadoMapper mapper,
            Clock clock) {
        this.aplicadoRepository = aplicadoRepository;
        this.pacienteService = pacienteService;
        this.questionarioService = questionarioService;
        this.mapper = mapper;
        this.clock = clock;
    }

    /**
     * Lista os questionários aplicados ao paciente, do mais recente para o mais antigo.
     *
     * @param pacienteId     paciente
     * @param profissionalId profissional autenticado
     * @return questionários aplicados com respostas
     */
    @Transactional(readOnly = true)
    public List<QuestionarioAplicadoResponse> listar(UUID pacienteId, UUID profissionalId) {
        pacienteService.obterDoProfissional(pacienteId, profissionalId);
        return aplicadoRepository.findAllByPacienteIdOrderByAplicadoEmDesc(pacienteId)
                .stream()
                .map(mapper::paraResponse)
                .toList();
    }

    /**
     * Busca um questionário aplicado.
     *
     * @param pacienteId     paciente
     * @param aplicadoId     questionário aplicado
     * @param profissionalId profissional autenticado
     * @return questionário aplicado com respostas
     */
    @Transactional(readOnly = true)
    public QuestionarioAplicadoResponse buscarPorId(UUID pacienteId, UUID aplicadoId, UUID profissionalId) {
        pacienteService.obterDoProfissional(pacienteId, profissionalId);
        return mapper.paraResponse(obterAplicado(pacienteId, aplicadoId));
    }

    /**
     * Aplica um modelo existente ao paciente. A data de aplicação é definida pelo servidor.
     *
     * @param pacienteId     paciente
     * @param profissionalId profissional autenticado
     * @param request         modelo e respostas
     * @return questionário aplicado
     */
    @Transactional
    public QuestionarioAplicadoResponse aplicar(
            UUID pacienteId, UUID profissionalId, AplicarQuestionarioRequest request) {
        Paciente paciente = pacienteService.obterDoProfissional(pacienteId, profissionalId);
        Questionario modelo = questionarioService.obterEntidade(request.questionarioId(), profissionalId);

        List<CampoErro> erros = new ArrayList<>();
        Map<UUID, RespostaRequest> respostas = indexarRespostas(modelo, request.respostas(), erros);

        QuestionarioAplicado aplicado = new QuestionarioAplicado(
                paciente, modelo.getId(), modelo.getTitulo(), modelo.getDescricao(), Instant.now(clock));
        for (Pergunta pergunta : modelo.getPerguntas()) {
            aplicado.adicionarItem(montarItem(aplicado, pergunta, respostas.get(pergunta.getId()), erros));
        }
        if (!erros.isEmpty()) {
            throw new RegraNegocioException(erros);
        }

        QuestionarioAplicado salvo = aplicadoRepository.saveAndFlush(aplicado);
        LOG.info("Questionário aplicado: id={}, modeloId={}, pacienteId={}", salvo.getId(), modelo.getId(), pacienteId);
        return mapper.paraResponse(salvo);
    }

    /**
     * Exclui um questionário aplicado, com suas respostas. A confirmação extra é responsabilidade
     * do cliente, pois a exclusão é definitiva.
     *
     * @param pacienteId     paciente
     * @param aplicadoId     questionário aplicado
     * @param profissionalId profissional autenticado
     */
    @Transactional
    public void excluir(UUID pacienteId, UUID aplicadoId, UUID profissionalId) {
        pacienteService.obterDoProfissional(pacienteId, profissionalId);
        QuestionarioAplicado aplicado = obterAplicado(pacienteId, aplicadoId);
        aplicadoRepository.delete(aplicado);
        LOG.info("Questionário aplicado excluído: id={}, pacienteId={}", aplicadoId, pacienteId);
    }

    private QuestionarioAplicado obterAplicado(UUID pacienteId, UUID aplicadoId) {
        return aplicadoRepository.findByIdAndPacienteId(aplicadoId, pacienteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        MensagensErro.QUESTIONARIO_APLICADO_NAO_ENCONTRADO));
    }

    private Map<UUID, RespostaRequest> indexarRespostas(
            Questionario modelo, List<RespostaRequest> brutas, List<CampoErro> erros) {
        Set<UUID> idsDoModelo = new HashSet<>();
        modelo.getPerguntas().forEach(pergunta -> idsDoModelo.add(pergunta.getId()));

        Map<UUID, RespostaRequest> respostas = new HashMap<>();
        List<RespostaRequest> entrada = brutas == null ? List.of() : brutas;
        for (int i = 0; i < entrada.size(); i++) {
            RespostaRequest resposta = entrada.get(i);
            String campo = "respostas[" + i + "]";
            if (resposta == null || resposta.perguntaId() == null) {
                erros.add(new CampoErro(campo, MensagensErro.PERGUNTA_INVALIDA));
            } else if (!idsDoModelo.contains(resposta.perguntaId())) {
                erros.add(new CampoErro(campo, MensagensErro.PERGUNTA_FORA_DO_QUESTIONARIO));
            } else if (respostas.putIfAbsent(resposta.perguntaId(), resposta) != null) {
                erros.add(new CampoErro(campo, MensagensErro.RESPOSTA_DUPLICADA));
            }
        }
        return respostas;
    }

    private ItemAplicado montarItem(
            QuestionarioAplicado aplicado, Pergunta pergunta, RespostaRequest resposta, List<CampoErro> erros) {
        String campo = "respostas." + pergunta.getId();
        String texto = resposta == null ? null : TextoUtils.trimParaNulo(resposta.texto());
        List<String> informadas = resposta == null || resposta.opcoesSelecionadas() == null
                ? List.of()
                : resposta.opcoesSelecionadas();

        List<String> selecionadas = List.of();
        if (pergunta.getTipo() == TipoPergunta.TEXTO) {
            if (!informadas.isEmpty()) {
                erros.add(new CampoErro(campo, MensagensErro.RESPOSTA_SOMENTE_TEXTO));
            } else if (pergunta.isObrigatoria() && texto == null) {
                erros.add(new CampoErro(campo, MensagensErro.RESPOSTA_OBRIGATORIA));
            }
        } else {
            if (texto != null) {
                erros.add(new CampoErro(campo, MensagensErro.RESPOSTA_SOMENTE_ALTERNATIVAS));
                texto = null;
            }
            selecionadas = validarAlternativas(pergunta, informadas, campo, erros);
            if (pergunta.isObrigatoria() && selecionadas.isEmpty() && informadas.isEmpty()) {
                erros.add(new CampoErro(campo, MensagensErro.RESPOSTA_OBRIGATORIA));
            }
        }

        return new ItemAplicado(
                aplicado,
                pergunta.getOrdem(),
                pergunta.getEnunciado(),
                pergunta.getTipo(),
                pergunta.isObrigatoria(),
                pergunta.getOpcoes(),
                texto,
                selecionadas);
    }

    /**
     * Confere se as alternativas marcadas existem na pergunta, sem repetição, e as devolve na
     * ordem em que aparecem na pergunta.
     */
    private List<String> validarAlternativas(
            Pergunta pergunta, List<String> informadas, String campo, List<CampoErro> erros) {
        Set<String> marcadas = new HashSet<>();
        boolean valido = true;
        for (String informada : informadas) {
            String alternativa = TextoUtils.normalizarEspacos(informada);
            if (alternativa == null || !pergunta.getOpcoes().contains(alternativa)) {
                erros.add(new CampoErro(campo, MensagensErro.ALTERNATIVA_INVALIDA));
                valido = false;
            } else if (!marcadas.add(alternativa)) {
                erros.add(new CampoErro(campo, MensagensErro.ALTERNATIVA_REPETIDA_NA_RESPOSTA));
                valido = false;
            }
        }
        if (valido && pergunta.getTipo() == TipoPergunta.MULTIPLA_ESCOLHA && marcadas.size() > 1) {
            erros.add(new CampoErro(campo, MensagensErro.SOMENTE_UMA_ALTERNATIVA));
            valido = false;
        }
        if (!valido) {
            return List.of();
        }
        return pergunta.getOpcoes().stream().filter(marcadas::contains).toList();
    }
}
