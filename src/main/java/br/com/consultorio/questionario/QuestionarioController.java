package br.com.consultorio.questionario;

import br.com.consultorio.common.constantes.ApiConstants;
import br.com.consultorio.common.security.UsuarioAutenticado;
import br.com.consultorio.questionario.dto.QuestionarioRequest;
import br.com.consultorio.questionario.dto.QuestionarioResponse;
import br.com.consultorio.questionario.dto.QuestionarioResumoResponse;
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
 * Endpoints dos modelos de questionário (menu Questionários do acesso rápido).
 */
@RestController
@RequestMapping(ApiConstants.QUESTIONARIOS_MODELOS)
@Tag(name = "Questionários")
@SecurityRequirement(name = "bearerAuth")
public class QuestionarioController {

    private final QuestionarioService questionarioService;

    public QuestionarioController(QuestionarioService questionarioService) {
        this.questionarioService = questionarioService;
    }

    /**
     * Lista os modelos do profissional.
     *
     * @param usuario profissional autenticado
     * @return modelos resumidos, do mais recente para o mais antigo
     */
    @GetMapping
    @Operation(summary = "Listar questionários do profissional")
    public ResponseEntity<List<QuestionarioResumoResponse>> listar(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(questionarioService.listar(usuario.id()));
    }

    /**
     * Busca um modelo com todas as perguntas e alternativas.
     *
     * @param id      modelo
     * @param usuario profissional autenticado
     * @return modelo completo
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar questionário com perguntas e alternativas")
    public ResponseEntity<QuestionarioResponse> buscar(
            @PathVariable UUID id,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(questionarioService.buscarPorId(id, usuario.id()));
    }

    /**
     * Cria um modelo no estilo formulário: perguntas de texto, múltipla escolha ou caixas de seleção.
     *
     * @param request título, descrição e perguntas
     * @param usuario profissional autenticado
     * @return modelo criado
     */
    @PostMapping
    @Operation(summary = "Criar questionário",
            description = "Perguntas do tipo TEXTO, MULTIPLA_ESCOLHA (uma alternativa) ou CAIXAS_SELECAO (várias).")
    public ResponseEntity<QuestionarioResponse> criar(
            @Valid @RequestBody QuestionarioRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        QuestionarioResponse response = questionarioService.criar(usuario.id(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Exclui um modelo. Os questionários já aplicados a pacientes são mantidos.
     *
     * @param id      modelo
     * @param usuario profissional autenticado
     * @return sem conteúdo
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir questionário",
            description = "Não afeta questionários já aplicados a pacientes.")
    public ResponseEntity<Void> excluir(
            @PathVariable UUID id,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        questionarioService.excluir(id, usuario.id());
        return ResponseEntity.noContent().build();
    }
}
