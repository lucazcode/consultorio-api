package br.com.consultorio.paciente;

import br.com.consultorio.common.constantes.MensagensErro;
import br.com.consultorio.common.dto.PaginaResponse;
import br.com.consultorio.common.exception.ConflitoException;
import br.com.consultorio.common.exception.CredenciaisInvalidasException;
import br.com.consultorio.common.exception.RecursoNaoEncontradoException;
import br.com.consultorio.common.exception.RegraNegocioException;
import br.com.consultorio.common.util.TextoUtils;
import br.com.consultorio.paciente.dto.PacienteDados;
import br.com.consultorio.paciente.dto.PacienteRequest;
import br.com.consultorio.paciente.dto.PacienteResponse;
import br.com.consultorio.paciente.dto.PacienteResumoResponse;
import br.com.consultorio.profissional.Profissional;
import br.com.consultorio.profissional.ProfissionalRepository;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Regras de negócio da ficha do paciente, incluindo isolamento por profissional,
 * validação de maioridade, responsável, CPF único e concorrência otimista.
 */
@Service
public class PacienteService {

    private static final Logger LOG = LoggerFactory.getLogger(PacienteService.class);
    private static final String CAMPO_ORDENACAO_PADRAO = "nome";
    private static final Set<String> CAMPOS_ORDENACAO_PERMITIDOS =
            Set.of("nome", "dataNascimento", "criadoEm", "atualizadoEm", "versao");

    private final PacienteRepository pacienteRepository;
    private final ProfissionalRepository profissionalRepository;
    private final PacienteNormalizador normalizador;
    private final PacienteMapper mapper;

    public PacienteService(
            PacienteRepository pacienteRepository,
            ProfissionalRepository profissionalRepository,
            PacienteNormalizador normalizador,
            PacienteMapper mapper) {
        this.pacienteRepository = pacienteRepository;
        this.profissionalRepository = profissionalRepository;
        this.normalizador = normalizador;
        this.mapper = mapper;
    }

    /**
     * Lista os pacientes do profissional autenticado com busca por nome e paginação.
     *
     * @param profissionalId profissional autenticado
     * @param busca           trecho do nome, opcional
     * @param pageable        paginação e ordenação
     * @return página de resumos
     */
    @Transactional(readOnly = true)
    public PaginaResponse<PacienteResumoResponse> listar(UUID profissionalId, String busca, Pageable pageable) {
        Pageable pageableSeguro = normalizarPageable(pageable);
        String termo = TextoUtils.trimParaNulo(busca);

        Page<Paciente> pagina = termo == null
                ? pacienteRepository.findAllByProfissionalId(profissionalId, pageableSeguro)
                : pacienteRepository.findByProfissionalIdAndNomeContainingIgnoreCase(
                        profissionalId, termo, pageableSeguro);

        return PaginaResponse.de(pagina.map(mapper::paraResumo));
    }

    /**
     * Busca a ficha completa de um paciente do profissional autenticado.
     *
     * @param id              identificador do paciente
     * @param profissionalId  profissional autenticado
     * @return ficha completa
     * @throws RecursoNaoEncontradoException quando não existe ou pertence a outro profissional
     */
    @Transactional(readOnly = true)
    public PacienteResponse buscarPorId(UUID id, UUID profissionalId) {
        return mapper.paraResponse(buscarEntidadeCompleta(id, profissionalId));
    }

    /**
     * Cria um paciente vinculado ao profissional autenticado.
     *
     * @param profissionalId profissional autenticado
     * @param request         dados da ficha
     * @return ficha criada
     */
    @Transactional
    public PacienteResponse criar(UUID profissionalId, PacienteRequest request) {
        Profissional profissional = profissionalRepository.findById(profissionalId)
                .orElseThrow(CredenciaisInvalidasException::new);

        PacienteDados dados = normalizador.normalizar(request);
        if (pacienteRepository.existsByProfissionalIdAndCpf(profissionalId, dados.cpf())) {
            throw new ConflitoException(MensagensErro.CPF_DUPLICADO);
        }

        Paciente paciente = mapper.paraEntidade(dados, profissional);
        try {
            paciente = pacienteRepository.saveAndFlush(paciente);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflitoException(MensagensErro.CPF_DUPLICADO);
        }

        LOG.info("Paciente criado: id={}", paciente.getId());
        return mapper.paraResponse(paciente);
    }

    /**
     * Atualiza a ficha do paciente. Anotações e questionários não são alterados por este fluxo.
     *
     * @param id              identificador do paciente
     * @param profissionalId  profissional autenticado
     * @param request         dados da ficha
     * @param ifMatch         versão opcional recebida no cabeçalho If-Match
     * @return ficha atualizada
     */
    @Transactional
    public PacienteResponse atualizar(UUID id, UUID profissionalId, PacienteRequest request, String ifMatch) {
        Paciente paciente = buscarEntidadeCompleta(id, profissionalId);

        Long versaoEsperada = resolverVersao(request.versao(), ifMatch);
        if (versaoEsperada != null && versaoEsperada != paciente.getVersao()) {
            throw new ConflitoException(MensagensErro.CONFLITO_VERSAO);
        }

        PacienteDados dados = normalizador.normalizar(request);
        if (pacienteRepository.existsByProfissionalIdAndCpfAndIdNot(profissionalId, dados.cpf(), id)) {
            throw new ConflitoException(MensagensErro.CPF_DUPLICADO);
        }

        mapper.atualizarEntidade(paciente, dados);
        try {
            paciente = pacienteRepository.saveAndFlush(paciente);
        } catch (ObjectOptimisticLockingFailureException ex) {
            throw new ConflitoException(MensagensErro.CONFLITO_VERSAO);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflitoException(MensagensErro.CPF_DUPLICADO);
        }

        LOG.info("Paciente atualizado: id={}", paciente.getId());
        return mapper.paraResponse(paciente);
    }

    /**
     * Remove a ficha do paciente e seus dados dependentes (responsável, anotações e questionários).
     *
     * @param id             identificador do paciente
     * @param profissionalId profissional autenticado
     */
    @Transactional
    public void remover(UUID id, UUID profissionalId) {
        Paciente paciente = buscarEntidadeCompleta(id, profissionalId);
        pacienteRepository.delete(paciente);
        LOG.info("Paciente removido: id={}", id);
    }

    /**
     * Obtém a entidade do paciente garantindo o isolamento por profissional.
     * Usado pelos módulos de anotações e questionários.
     *
     * @param id             identificador do paciente
     * @param profissionalId profissional autenticado
     * @return entidade gerenciada
     */
    @Transactional(readOnly = true)
    public Paciente obterDoProfissional(UUID id, UUID profissionalId) {
        return pacienteRepository.findByIdAndProfissionalId(id, profissionalId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MensagensErro.PACIENTE_NAO_ENCONTRADO));
    }

    private Paciente buscarEntidadeCompleta(UUID id, UUID profissionalId) {
        return pacienteRepository.buscarCompletoPorIdEProfissional(id, profissionalId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MensagensErro.PACIENTE_NAO_ENCONTRADO));
    }

    private Pageable normalizarPageable(Pageable pageable) {
        Sort sort = pageable.getSort();
        if (sort.isUnsorted()) {
            sort = Sort.by(Sort.Direction.ASC, CAMPO_ORDENACAO_PADRAO);
        } else {
            for (Sort.Order ordem : sort) {
                if (!CAMPOS_ORDENACAO_PERMITIDOS.contains(ordem.getProperty())) {
                    throw new RegraNegocioException("sort", "Ordenação não permitida.");
                }
            }
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }

    private Long resolverVersao(Long versaoCorpo, String ifMatch) {
        if (versaoCorpo != null) {
            return versaoCorpo;
        }
        String valor = TextoUtils.trimParaNulo(ifMatch);
        if (valor == null || "*".equals(valor)) {
            return null;
        }

        String limpo = valor.replace("W/", "").replace("\"", "").trim();
        try {
            return Long.valueOf(limpo);
        } catch (NumberFormatException ex) {
            throw new RegraNegocioException("If-Match", "Cabeçalho If-Match inválido.");
        }
    }
}
