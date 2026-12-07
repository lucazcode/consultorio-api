package br.com.consultorio.paciente;

import br.com.consultorio.common.constantes.ApiConstants;
import br.com.consultorio.common.dto.PaginaResponse;
import br.com.consultorio.common.security.UsuarioAutenticado;
import br.com.consultorio.paciente.dto.PacienteRequest;
import br.com.consultorio.paciente.dto.PacienteResponse;
import br.com.consultorio.paciente.dto.PacienteResumoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Endpoints da ficha do paciente.
 */
@RestController
@RequestMapping(ApiConstants.PACIENTES)
@Tag(name = "Pacientes")
@SecurityRequirement(name = "bearerAuth")
public class PacienteController {

    private final PacienteService pacienteService;

    public PacienteController(PacienteService pacienteService) {
        this.pacienteService = pacienteService;
    }

    /**
     * Lista os pacientes do profissional autenticado com busca e paginação.
     *
     * @param busca    trecho do nome
     * @param pageable paginação
     * @param usuario  profissional autenticado
     * @return página de resumos
     */
    @GetMapping
    @Operation(summary = "Listar pacientes", description = "Retorna uma página de resumos, ordenada por nome.")
    public ResponseEntity<PaginaResponse<PacienteResumoResponse>> listar(
            @RequestParam(name = "busca", required = false, defaultValue = "") String busca,
            @PageableDefault(size = 10, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(pacienteService.listar(usuario.id(), busca, pageable));
    }

    /**
     * Busca a ficha completa do paciente.
     *
     * @param id      paciente
     * @param usuario profissional autenticado
     * @return ficha completa
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar paciente por id")
    public ResponseEntity<PacienteResponse> buscar(
            @PathVariable UUID id,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(pacienteService.buscarPorId(id, usuario.id()));
    }

    /**
     * Cria uma ficha de paciente.
     *
     * @param request dados
     * @param usuario profissional autenticado
     * @return ficha criada com Location
     */
    @PostMapping
    @Operation(summary = "Criar paciente")
    public ResponseEntity<PacienteResponse> criar(
            @Valid @RequestBody PacienteRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        PacienteResponse response = pacienteService.criar(usuario.id(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Atualiza a ficha do paciente. O cabeçalho If-Match ou o campo {@code versao} do corpo
     * podem ser usados para concorrência otimista.
     *
     * @param id      paciente
     * @param request dados
     * @param ifMatch versão opcional no formato ETag
     * @param usuario profissional autenticado
     * @return ficha atualizada
     */
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar paciente",
            description = "Não altera anotações nem questionários. Aceita If-Match ou o campo versao.")
    public ResponseEntity<PacienteResponse> atualizar(
            @PathVariable UUID id,
            @Valid @RequestBody PacienteRequest request,
            @RequestHeader(name = "If-Match", required = false) String ifMatch,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(pacienteService.atualizar(id, usuario.id(), request, ifMatch));
    }

    /**
     * Remove a ficha do paciente e seus dados dependentes.
     *
     * @param id      paciente
     * @param usuario profissional autenticado
     * @return 204 sem corpo
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Remover paciente")
    public ResponseEntity<Void> remover(
            @PathVariable UUID id,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        pacienteService.remover(id, usuario.id());
        return ResponseEntity.noContent().build();
    }
}
