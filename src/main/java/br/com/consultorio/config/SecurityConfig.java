package br.com.consultorio.config;

import br.com.consultorio.auth.JwtAuthenticationFilter;
import br.com.consultorio.common.constantes.ApiConstants;
import br.com.consultorio.common.constantes.MensagensErro;
import br.com.consultorio.common.constantes.ProblemTypes;
import br.com.consultorio.common.security.SecurityProblemWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuração stateless de segurança: JWT, CORS, BCrypt, headers padrão e CSRF desabilitado.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final SecurityProblemWriter securityProblemWriter;
    private final boolean openapiPublico;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            SecurityProblemWriter securityProblemWriter,
            @Value("${app.openapi.publico:false}") boolean openapiPublico) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.securityProblemWriter = securityProblemWriter;
        this.openapiPublico = openapiPublico;
    }

    /**
     * Define a cadeia de filtros da API.
     *
     * @param http configuração do Spring Security
     * @return cadeia de filtros
     * @throws Exception em caso de configuração inválida
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::deny))
                .authorizeHttpRequests(autorizacao -> {
                    autorizacao.requestMatchers(HttpMethod.POST, ApiConstants.AUTH + "/login").permitAll();
                    autorizacao.requestMatchers("/actuator/health", "/actuator/health/**", "/error").permitAll();
                    if (openapiPublico) {
                        autorizacao.requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html").permitAll();
                    }
                    autorizacao.anyRequest().authenticated();
                })
                .exceptionHandling(excecao -> excecao
                        .authenticationEntryPoint((request, response, exception) ->
                                securityProblemWriter.escrever(
                                        response,
                                        HttpStatus.UNAUTHORIZED,
                                        ProblemTypes.NAO_AUTENTICADO,
                                        MensagensErro.NAO_AUTENTICADO,
                                        MensagensErro.TOKEN_INVALIDO))
                        .accessDeniedHandler((request, response, exception) ->
                                securityProblemWriter.escrever(
                                        response,
                                        HttpStatus.FORBIDDEN,
                                        ProblemTypes.ACESSO_NEGADO,
                                        "Acesso negado",
                                        MensagensErro.ACESSO_NEGADO)))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable);

        return http.build();
    }

    /**
     * Codificador de senhas BCrypt.
     *
     * @return codificador
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
