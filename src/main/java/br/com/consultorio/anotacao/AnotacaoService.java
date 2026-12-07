package br.com.consultorio.anotacao;

import br.com.consultorio.anotacao.dto.AnotacaoRequest;
import br.com.consultorio.anotacao.dto.AnotacaoResponse;
import br.com.consultorio.common.constantes.MensagensErro;
import br.com.consultorio.common.exception.RegraNegocioException;
import br.com.consultorio.common.util.TextoUtils;
import br.com.consultorio.config.AnotacaoProperties;
import br.com.consultorio.paciente.Paciente;
import br.com.consultorio.paciente.PacienteService;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Regras de anotação clínica: texto obrigatório, limite configurável, data do servidor
 * e isolamento pelo profissional do paciente.
 */
@Service
public class AnotacaoService {

    private static final Logger LOG = LoggerFactory.getLogger(AnotacaoService.class);

    private final AnotacaoRepository anotacaoRepository;
    private final PacienteService pacienteService;
    private final AnotacaoMapper mapper;
    private final AnotacaoProperties properties;
    private final Clock clock;

    public AnotacaoService(
            AnotacaoRepository anotacaoRepository,
            PacienteService pacienteService,
            AnotacaoMapper mapper,
            AnotacaoProperties properties,
            Clock clock) {
        this.anotacaoRepository = anotacaoRepository;
        this.pacienteService = pacienteService;
        this.mapper = mapper;
        this.properties = properties;
        this.clock = clock;
    }

    /**
     * Lista as anotações do paciente da mais recente para a mais antiga.
     *
     * @param pacienteId     paciente
     * @param profissionalId profissional autenticado
     * @return anotações
     */
    @Transactional(readOnly = true)
    public List<AnotacaoResponse> listar(UUID pacienteId, UUID profissionalId) {
        pacienteService.obterDoProfissional(pacienteId, profissionalId);
        return anotacaoRepository.findAllByPacienteIdOrderByCriadaEmDesc(pacienteId)
                .stream()
                .map(mapper::paraResponse)
                .toList();
    }

    /**
     * Cria uma anotação com data/hora definida pelo servidor.
     *
     * @param pacienteId     paciente
     * @param profissionalId profissional autenticado
     * @param request         texto da anotação
     * @return anotação criada
     */
    @Transactional
    public AnotacaoResponse criar(UUID pacienteId, UUID profissionalId, AnotacaoRequest request) {
        Paciente paciente = pacienteService.obterDoProfissional(pacienteId, profissionalId);

        String texto = TextoUtils.trimParaNulo(request.texto());
        if (texto == null) {
            throw new RegraNegocioException("texto", MensagensErro.ANOTACAO_TEXTO_OBRIGATORIO);
        }
        if (texto.length() > properties.maxLength()) {
            throw new RegraNegocioException(
                    "texto", MensagensErro.anotacaoMuitoLonga(properties.maxLength()));
        }

        Anotacao anotacao = new Anotacao(paciente, texto, Instant.now(clock));
        Anotacao salva = anotacaoRepository.saveAndFlush(anotacao);
        LOG.info("Anotação criada: id={}, pacienteId={}", salva.getId(), pacienteId);
        return mapper.paraResponse(salva);
    }
}
