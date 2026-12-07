package br.com.consultorio.questionario.aplicado;

import br.com.consultorio.common.constantes.ApiConstants;
import br.com.consultorio.common.security.UsuarioAutenticado;
import br.com.consultorio.questionario.aplicado.dto.AplicarQuestionarioRequest;
import br.com.consultorio.questionario.aplicado.dto.QuestionarioAplicadoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Endpoints de questionários aplicados a um paciente. Não há criação de questionário aqui:
 * só é possível aplicar um modelo criado no menu Questionários.
 */
@RestController
@RequestMapping(ApiConstants.PACIENTES + "/{pacienteId}" + ApiConstants.QUESTIONARIOS)
@Tag(name = "Questionários aplicados")
@SecurityRequirement(name = "bearerAuth")
public class QuestionarioAplicadoController {

    private final QuestionarioAplicadoService aplicadoService;

    public QuestionarioAplicadoController(QuestionarioAplicadoService aplicadoService) {
        this.aplicadoService = aplicadoService;
    }

    /**
     * Lista os questionários aplicados ao paciente.
     *
     * @param pacienteId paciente
     * @param usuario    profissional autenticado
     * @return questionários aplicados, do mais recente para o mais antigo
     */
    @GetMapping
    @Operation(summary = "Listar questionários aplicados ao paciente")
    public ResponseEntity<List<QuestionarioAplicadoResponse>> listar(
            @PathVariable UUID pacienteId,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(aplicadoService.listar(pacienteId, usuario.id()));
    }

    /**
     * Busca um questionário aplicado com as respostas.
     *
     * @param pacienteId paciente
     * @param aplicadoId questionário aplicado
     * @param usuario    profissional autenticado
     * @return questionário aplicado
     */
    @GetMapping("/{aplicadoId}")
    @Operation(summary = "Buscar questionário aplicado")
    public ResponseEntity<QuestionarioAplicadoResponse> buscar(
            @PathVariable UUID pacienteId,
            @PathVariable UUID aplicadoId,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(aplicadoService.buscarPorId(pacienteId, aplicadoId, usuario.id()));
    }

    /**
     * Aplica um questionário existente ao paciente, com as respostas.
     *
     * @param pacienteId paciente
     * @param request     modelo e respostas
     * @param usuario     profissional autenticado
     * @return questionário aplicado
     */
    @PostMapping
    @Operation(summary = "Aplicar questionário existente ao paciente",
            description = "Usa um questionário criado em /questionarios. As perguntas são copiadas no momento da aplicação.")
    public ResponseEntity<QuestionarioAplicadoResponse> aplicar(
            @PathVariable UUID pacienteId,
            @Valid @RequestBody AplicarQuestionarioRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        QuestionarioAplicadoResponse response = aplicadoService.aplicar(pacienteId, usuario.id(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{aplicadoId}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Exclui um questionário aplicado e suas respostas.
     *
     * @param pacienteId paciente
     * @param aplicadoId questionário aplicado
     * @param usuario    profissional autenticado
     * @return sem conteúdo
     */
    @DeleteMapping("/{aplicadoId}")
    @Operation(summary = "Excluir questionário aplicado",
            description = "Exclusão definitiva. O cliente deve pedir confirmação antes de chamar.")
    public ResponseEntity<Void> excluir(
            @PathVariable UUID pacienteId,
            @PathVariable UUID aplicadoId,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        aplicadoService.excluir(pacienteId, aplicadoId, usuario.id());
        return ResponseEntity.noContent().build();
    }
}
