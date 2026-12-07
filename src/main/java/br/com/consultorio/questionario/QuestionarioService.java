package br.com.consultorio.questionario;

import br.com.consultorio.common.constantes.MensagensErro;
import br.com.consultorio.common.constantes.RegrasNegocio;
import br.com.consultorio.common.exception.CampoErro;
import br.com.consultorio.common.exception.CredenciaisInvalidasException;
import br.com.consultorio.common.exception.RecursoNaoEncontradoException;
import br.com.consultorio.common.exception.RegraNegocioException;
import br.com.consultorio.common.util.TextoUtils;
import br.com.consultorio.profissional.Profissional;
import br.com.consultorio.profissional.ProfissionalRepository;
import br.com.consultorio.questionario.dto.PerguntaRequest;
import br.com.consultorio.questionario.dto.QuestionarioRequest;
import br.com.consultorio.questionario.dto.QuestionarioResponse;
import br.com.consultorio.questionario.dto.QuestionarioResumoResponse;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Regras dos modelos de questionário: criação com perguntas de texto ou de escolha, listagem,
 * consulta e exclusão, sempre isolados pelo profissional dono.
 */
@Service
public class QuestionarioService {

    private static final Logger LOG = LoggerFactory.getLogger(QuestionarioService.class);

    private final QuestionarioRepository questionarioRepository;
    private final ProfissionalRepository profissionalRepository;
    private final QuestionarioMapper mapper;
    private final Clock clock;

    public QuestionarioService(
            QuestionarioRepository questionarioRepository,
            ProfissionalRepository profissionalRepository,
            QuestionarioMapper mapper,
            Clock clock) {
        this.questionarioRepository = questionarioRepository;
        this.profissionalRepository = profissionalRepository;
        this.mapper = mapper;
        this.clock = clock;
    }

    /**
     * Lista os modelos do profissional, do mais recente para o mais antigo.
     *
     * @param profissionalId profissional autenticado
     * @return modelos resumidos
     */
    @Transactional(readOnly = true)
    public List<QuestionarioResumoResponse> listar(UUID profissionalId) {
        return questionarioRepository.findAllByProfissionalIdOrderByCriadoEmDesc(profissionalId)
                .stream()
                .map(mapper::paraResumo)
                .toList();
    }

    /**
     * Busca um modelo completo, com perguntas e alternativas.
     *
     * @param id             modelo
     * @param profissionalId profissional autenticado
     * @return modelo completo
     */
    @Transactional(readOnly = true)
    public QuestionarioResponse buscarPorId(UUID id, UUID profissionalId) {
        return mapper.paraResponse(obterEntidade(id, profissionalId));
    }

    /**
     * Cria um modelo. A ordem das perguntas é a da lista recebida e a data é definida pelo servidor.
     *
     * @param profissionalId profissional autenticado
     * @param request         título, descrição e perguntas
     * @return modelo criado
     */
    @Transactional
    public QuestionarioResponse criar(UUID profissionalId, QuestionarioRequest request) {
        Profissional profissional = profissionalRepository.findById(profissionalId)
                .orElseThrow(CredenciaisInvalidasException::new);

        String titulo = TextoUtils.normalizarEspacos(request.titulo());
        if (titulo == null) {
            throw new RegraNegocioException("titulo", MensagensErro.TITULO_OBRIGATORIO);
        }

        List<CampoErro> erros = new ArrayList<>();
        Questionario questionario = new Questionario(
                profissional,
                titulo,
                TextoUtils.trimParaNulo(request.descricao()),
                Instant.now(clock));

        List<PerguntaRequest> perguntas = request.perguntas();
        for (int i = 0; i < perguntas.size(); i++) {
            if (perguntas.get(i) == null) {
                erros.add(new CampoErro("perguntas[" + i + "]", MensagensErro.PERGUNTA_INVALIDA));
                continue;
            }
            Pergunta pergunta = montarPergunta(questionario, i, perguntas.get(i), erros);
            if (pergunta != null) {
                questionario.adicionarPergunta(pergunta);
            }
        }
        if (!erros.isEmpty()) {
            throw new RegraNegocioException(erros);
        }

        Questionario salvo = questionarioRepository.saveAndFlush(questionario);
        LOG.info("Questionário criado: id={}, profissionalId={}, perguntas={}",
                salvo.getId(), profissionalId, perguntas.size());
        return mapper.paraResponse(salvo);
    }

    /**
     * Exclui um modelo. Questionários já aplicados a pacientes não são afetados, pois guardam
     * uma cópia das perguntas.
     *
     * @param id             modelo
     * @param profissionalId profissional autenticado
     */
    @Transactional
    public void excluir(UUID id, UUID profissionalId) {
        Questionario questionario = obterEntidade(id, profissionalId);
        questionarioRepository.delete(questionario);
        LOG.info("Questionário excluído: id={}, profissionalId={}", id, profissionalId);
    }

    /**
     * Obtém a entidade garantindo o isolamento por profissional. Usado também na aplicação a pacientes.
     *
     * @param id             modelo
     * @param profissionalId profissional autenticado
     * @return entidade do modelo
     */
    @Transactional(readOnly = true)
    public Questionario obterEntidade(UUID id, UUID profissionalId) {
        return questionarioRepository.findByIdAndProfissionalId(id, profissionalId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MensagensErro.QUESTIONARIO_NAO_ENCONTRADO));
    }

    private Pergunta montarPergunta(
            Questionario questionario, int indice, PerguntaRequest request, List<CampoErro> erros) {
        String campoOpcoes = "perguntas[" + indice + "].opcoes";
        String enunciado = TextoUtils.normalizarEspacos(request.enunciado());
        if (enunciado == null) {
            erros.add(new CampoErro("perguntas[" + indice + "].enunciado",
                    "O enunciado da pergunta é obrigatório."));
            return null;
        }

        List<String> opcoes = List.of();
        if (request.tipo().ehDeEscolha()) {
            opcoes = normalizarAlternativas(request.opcoes(), campoOpcoes, erros);
        }
        boolean obrigatoria = Boolean.TRUE.equals(request.obrigatoria());
        return new Pergunta(questionario, indice, enunciado, request.tipo(), obrigatoria, opcoes);
    }

    private List<String> normalizarAlternativas(List<String> bruto, String campo, List<CampoErro> erros) {
        List<String> alternativas = new ArrayList<>();
        Set<String> vistas = new HashSet<>();
        boolean valido = true;

        List<String> entrada = bruto == null ? List.of() : bruto;
        for (String texto : entrada) {
            String alternativa = TextoUtils.normalizarEspacos(texto);
            if (alternativa == null) {
                erros.add(new CampoErro(campo, MensagensErro.ALTERNATIVA_EM_BRANCO));
                valido = false;
            } else if (alternativa.length() > RegrasNegocio.TAMANHO_MAXIMO_ALTERNATIVA) {
                erros.add(new CampoErro(campo, MensagensErro.ALTERNATIVA_MUITO_LONGA));
                valido = false;
            } else if (!vistas.add(alternativa.toLowerCase(Locale.ROOT))) {
                erros.add(new CampoErro(campo, MensagensErro.ALTERNATIVAS_REPETIDAS));
                valido = false;
            } else {
                alternativas.add(alternativa);
            }
        }
        if (valido && alternativas.size() < RegrasNegocio.MINIMO_ALTERNATIVAS_ESCOLHA) {
            erros.add(new CampoErro(campo, MensagensErro.ALTERNATIVAS_INSUFICIENTES));
        }
        return alternativas;
    }
}
