package br.com.consultorio.auth;

import br.com.consultorio.auth.dto.LoginRequest;
import br.com.consultorio.auth.dto.LoginResponse;
import br.com.consultorio.auth.dto.ProfissionalResumo;
import br.com.consultorio.common.exception.CredenciaisInvalidasException;
import br.com.consultorio.common.util.TextoUtils;
import br.com.consultorio.profissional.Profissional;
import br.com.consultorio.profissional.ProfissionalRepository;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Autenticação por e-mail e senha com BCrypt e resposta genérica para credenciais inválidas.
 */
@Service
public class AuthService {

    private static final Logger LOG = LoggerFactory.getLogger(AuthService.class);
    private static final String TIPO_TOKEN = "Bearer";

    private final ProfissionalRepository profissionalRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LoginRateLimiter rateLimiter;
    private final String hashDummy;

    public AuthService(
            ProfissionalRepository profissionalRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            LoginRateLimiter rateLimiter) {
        this.profissionalRepository = profissionalRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.rateLimiter = rateLimiter;
        this.hashDummy = passwordEncoder.encode("credencial-invalida");
    }

    /**
     * Autentica o profissional e emite um JWT. O custo de BCrypt é aplicado mesmo quando
     * o e-mail não existe, reduzindo a diferença de tempo entre os casos.
     *
     * @param request             credenciais
     * @param identificadorCliente chave de rate limiting (IP + e-mail)
     * @return token e dados do profissional
     */
    @Transactional(readOnly = true)
    public LoginResponse autenticar(LoginRequest request, String identificadorCliente) {
        rateLimiter.verificar(identificadorCliente);

        String email = TextoUtils.normalizarEmail(request.email());
        Optional<Profissional> profissional = profissionalRepository.findByEmailIgnoreCase(email);

        boolean senhaConfere = profissional
                .map(encontrado -> passwordEncoder.matches(request.senha(), encontrado.getSenhaHash()))
                .orElseGet(() -> {
                    passwordEncoder.matches(request.senha(), hashDummy);
                    return false;
                });

        if (profissional.isEmpty() || !senhaConfere) {
            rateLimiter.registrarFalha(identificadorCliente);
            LOG.warn("Falha de autenticação.");
            throw new CredenciaisInvalidasException();
        }

        rateLimiter.limpar(identificadorCliente);
        Profissional autenticado = profissional.orElseThrow(CredenciaisInvalidasException::new);
        TokenGerado token = jwtService.gerar(autenticado);
        LOG.info("Autenticação realizada: profissionalId={}", autenticado.getId());

        return new LoginResponse(
                token.valor(),
                TIPO_TOKEN,
                token.expiraEm(),
                new ProfissionalResumo(autenticado.getId(), autenticado.getNome(), autenticado.getEmail()));
    }
}
