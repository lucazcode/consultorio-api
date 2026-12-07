package br.com.consultorio.auth;

import br.com.consultorio.config.JwtProperties;
import br.com.consultorio.profissional.Profissional;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

/**
 * Geração e leitura de tokens JWT stateless com assinatura HMAC.
 */
@Service
public class JwtService {

    private final JwtProperties properties;
    private final Clock clock;
    private final SecretKey chave;

    public JwtService(JwtProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
        this.chave = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Gera um token cujo sujeito é o identificador do profissional.
     *
     * @param profissional profissional autenticado
     * @return token e expiração
     */
    public TokenGerado gerar(Profissional profissional) {
        Instant agora = clock.instant();
        Instant expiraEm = agora.plus(properties.expiration());
        String token = Jwts.builder()
                .subject(profissional.getId().toString())
                .issuedAt(Date.from(agora))
                .expiration(Date.from(expiraEm))
                .signWith(chave)
                .compact();
        return new TokenGerado(token, expiraEm);
    }

    /**
     * Extrai o identificador do profissional de um token válido.
     *
     * @param token JWT compacto
     * @return identificador do profissional
     * @throws io.jsonwebtoken.JwtException quando o token é inválido ou expirado
     */
    public UUID extrairProfissionalId(String token) {
        String subject = Jwts.parser()
                .verifyWith(chave)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
        return UUID.fromString(subject);
    }
}
