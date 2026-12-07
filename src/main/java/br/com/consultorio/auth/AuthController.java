package br.com.consultorio.auth;

import br.com.consultorio.auth.dto.LoginRequest;
import br.com.consultorio.auth.dto.LoginResponse;
import br.com.consultorio.common.constantes.ApiConstants;
import br.com.consultorio.common.util.TextoUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint público de autenticação.
 */
@RestController
@RequestMapping(ApiConstants.AUTH)
@Tag(name = "Autenticação")
@SecurityRequirements
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Autentica o profissional e devolve um JWT.
     *
     * @param request     e-mail e senha
     * @param httpRequest requisição, usada para compor a chave de rate limiting
     * @return token e dados básicos
     */
    @PostMapping("/login")
    @Operation(summary = "Autenticar profissional", description = "Retorna um token JWT do tipo Bearer.")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        String chave = httpRequest.getRemoteAddr() + "|" + TextoUtils.normalizarEmail(request.email());
        return ResponseEntity.ok(authService.autenticar(request, chave));
    }
}
