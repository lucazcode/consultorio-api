package br.com.consultorio.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

/**
 * Escreve respostas de segurança no formato RFC 7807.
 */
@Component
public class SecurityProblemWriter {

    private final ObjectMapper objectMapper;

    public SecurityProblemWriter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Serializa um ProblemDetail na resposta HTTP.
     *
     * @param response resposta
     * @param status   status HTTP
     * @param tipo     URI do tipo do problema
     * @param titulo   título legível
     * @param detalhe  detalhe legível
     * @throws IOException em caso de falha de escrita
     */
    public void escrever(
            HttpServletResponse response,
            HttpStatus status,
            String tipo,
            String titulo,
            String detalhe) throws IOException {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setType(URI.create(tipo));
        problema.setTitle(titulo);

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        if (status == HttpStatus.UNAUTHORIZED) {
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        }
        objectMapper.writeValue(response.getOutputStream(), problema);
    }
}
