package br.com.consultorio.anotacao;

import br.com.consultorio.anotacao.dto.AnotacaoRequest;
import br.com.consultorio.anotacao.dto.AnotacaoResponse;
import br.com.consultorio.common.constantes.ApiConstants;
import br.com.consultorio.common.security.UsuarioAutenticado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Endpoints de anotações de um paciente.
 */
@RestController
@RequestMapping(ApiConstants.PACIENTES + "/{pacienteId}" + ApiConstants.ANOTACOES)
@Tag(name = "Anotações")
@SecurityRequirement(name = "bearerAuth")
public class AnotacaoController {

    private final AnotacaoService anotacaoService;

    public AnotacaoController(AnotacaoService anotacaoService) {
        this.anotacaoService = anotacaoService;
    }

    /**
     * Lista anotações da mais recente para a mais antiga.
     *
     * @param pacienteId paciente
     * @param usuario    profissional autenticado
     * @return anotações
     */
    @GetMapping
    @Operation(summary = "Listar anotações do paciente")
    public ResponseEntity<List<AnotacaoResponse>> listar(
            @PathVariable UUID pacienteId,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(anotacaoService.listar(pacienteId, usuario.id()));
    }

    /**
     * Cria uma anotação. A data/hora é sempre definida pelo servidor.
     *
     * @param pacienteId paciente
     * @param request     texto
     * @param usuario     profissional autenticado
     * @return anotação criada
     */
    @PostMapping
    @Operation(summary = "Criar anotação do paciente")
    public ResponseEntity<AnotacaoResponse> criar(
            @PathVariable UUID pacienteId,
            @Valid @RequestBody AnotacaoRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        AnotacaoResponse response = anotacaoService.criar(pacienteId, usuario.id(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{anotacaoId}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }
}
