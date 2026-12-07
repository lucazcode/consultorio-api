package br.com.consultorio.common.exception;

import br.com.consultorio.common.constantes.MensagensErro;
import br.com.consultorio.common.constantes.ProblemTypes;
import jakarta.validation.ConstraintViolationException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Tratamento global de exceções no formato RFC 7807, sempre em português do Brasil.
 * Nenhum stack trace ou detalhe interno é enviado ao cliente.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String MENSAGEM_VALOR_INVALIDO = "Valor inválido.";
    private static final String TITULO_NAO_ENCONTRADO = "Não encontrado";
    private static final String TITULO_CONFLITO = "Conflito";
    private static final String TITULO_NAO_AUTENTICADO = "Não autenticado";
    private static final String TITULO_MUITAS_TENTATIVAS = "Muitas tentativas";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> tratarValidacao(MethodArgumentNotValidException ex) {
        List<CampoErro> erros = new ArrayList<>();
        for (FieldError erro : ex.getBindingResult().getFieldErrors()) {
            erros.add(new CampoErro(erro.getField(), mensagemOuPadrao(erro.getDefaultMessage())));
        }
        ex.getBindingResult().getGlobalErrors().forEach(erro ->
                erros.add(new CampoErro("requisicao", mensagemOuPadrao(erro.getDefaultMessage()))));
        erros.sort(Comparator.comparing(CampoErro::campo));
        return problema(
                HttpStatus.BAD_REQUEST,
                ProblemTypes.DADOS_INVALIDOS,
                MensagensErro.DADOS_INVALIDOS,
                MensagensErro.VERIFIQUE_CAMPOS,
                erros);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> tratarConstraintViolation(ConstraintViolationException ex) {
        List<CampoErro> erros = ex.getConstraintViolations().stream()
                .map(violacao -> new CampoErro(
                        violacao.getPropertyPath().toString(),
                        mensagemOuPadrao(violacao.getMessage())))
                .sorted(Comparator.comparing(CampoErro::campo))
                .toList();
        return problema(
                HttpStatus.BAD_REQUEST,
                ProblemTypes.DADOS_INVALIDOS,
                MensagensErro.DADOS_INVALIDOS,
                MensagensErro.VERIFIQUE_CAMPOS,
                erros);
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ProblemDetail> tratarRegraNegocio(RegraNegocioException ex) {
        return problema(
                HttpStatus.BAD_REQUEST,
                ProblemTypes.DADOS_INVALIDOS,
                MensagensErro.DADOS_INVALIDOS,
                MensagensErro.VERIFIQUE_CAMPOS,
                ex.getErros());
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ProblemDetail> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        return problema(
                HttpStatus.NOT_FOUND,
                ProblemTypes.NAO_ENCONTRADO,
                TITULO_NAO_ENCONTRADO,
                ex.getMessage(),
                List.of());
    }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ProblemDetail> tratarConflito(ConflitoException ex) {
        return problema(
                HttpStatus.CONFLICT,
                ProblemTypes.CONFLITO,
                TITULO_CONFLITO,
                ex.getMessage(),
                List.of());
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ProblemDetail> tratarCredenciaisInvalidas(CredenciaisInvalidasException ex) {
        return problema(
                HttpStatus.UNAUTHORIZED,
                ProblemTypes.NAO_AUTENTICADO,
                TITULO_NAO_AUTENTICADO,
                ex.getMessage(),
                List.of());
    }

    @ExceptionHandler(MuitasTentativasException.class)
    public ResponseEntity<ProblemDetail> tratarMuitasTentativas(MuitasTentativasException ex) {
        return problema(
                HttpStatus.TOO_MANY_REQUESTS,
                ProblemTypes.MUITAS_TENTATIVAS,
                TITULO_MUITAS_TENTATIVAS,
                ex.getMessage(),
                List.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> tratarCorpoInvalido(HttpMessageNotReadableException ex) {
        return problema(
                HttpStatus.BAD_REQUEST,
                ProblemTypes.REQUISICAO_INVALIDA,
                MensagensErro.REQUISICAO_INVALIDA,
                MensagensErro.CORPO_INVALIDO,
                List.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> tratarTipoInvalido(MethodArgumentTypeMismatchException ex) {
        String detalhe = "Parâmetro '" + ex.getName() + "' inválido.";
        return problema(
                HttpStatus.BAD_REQUEST,
                ProblemTypes.REQUISICAO_INVALIDA,
                MensagensErro.REQUISICAO_INVALIDA,
                detalhe,
                List.of());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ProblemDetail> tratarParametroAusente(MissingServletRequestParameterException ex) {
        return problema(
                HttpStatus.BAD_REQUEST,
                ProblemTypes.REQUISICAO_INVALIDA,
                MensagensErro.REQUISICAO_INVALIDA,
                "Parâmetro '" + ex.getParameterName() + "' é obrigatório.",
                List.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ProblemDetail> tratarRecursoInexistente(NoResourceFoundException ex) {
        return problema(
                HttpStatus.NOT_FOUND,
                ProblemTypes.NAO_ENCONTRADO,
                TITULO_NAO_ENCONTRADO,
                MensagensErro.RECURSO_NAO_ENCONTRADO,
                List.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ProblemDetail> tratarMetodoNaoSuportado(HttpRequestMethodNotSupportedException ex) {
        return problema(
                HttpStatus.METHOD_NOT_ALLOWED,
                ProblemTypes.REQUISICAO_INVALIDA,
                MensagensErro.REQUISICAO_INVALIDA,
                MensagensErro.METODO_NAO_SUPORTADO,
                List.of());
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> tratarConcorrencia(ObjectOptimisticLockingFailureException ex) {
        return problema(
                HttpStatus.CONFLICT,
                ProblemTypes.CONFLITO,
                TITULO_CONFLITO,
                MensagensErro.CONFLITO_VERSAO,
                List.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> tratarIntegridade(DataIntegrityViolationException ex) {
        LOG.warn("Violação de integridade de dados.");
        return problema(
                HttpStatus.CONFLICT,
                ProblemTypes.CONFLITO,
                TITULO_CONFLITO,
                MensagensErro.CONFLITO_DADOS,
                List.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> tratarAcessoNegado(AccessDeniedException ex) {
        return problema(
                HttpStatus.FORBIDDEN,
                ProblemTypes.ACESSO_NEGADO,
                "Acesso negado",
                MensagensErro.ACESSO_NEGADO,
                List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> tratarErroInesperado(Exception ex) {
        LOG.error("Erro interno não tratado: {}", ex.getClass().getSimpleName());
        return problema(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ProblemTypes.ERRO_INTERNO,
                "Erro interno",
                MensagensErro.ERRO_INTERNO,
                List.of());
    }

    private String mensagemOuPadrao(String mensagem) {
        return mensagem == null || mensagem.isBlank() ? MENSAGEM_VALOR_INVALIDO : mensagem;
    }

    private ResponseEntity<ProblemDetail> problema(
            HttpStatus status,
            String tipo,
            String titulo,
            String detalhe,
            List<CampoErro> erros) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setType(URI.create(tipo));
        problema.setTitle(titulo);
        if (!erros.isEmpty()) {
            problema.setProperty("erros", erros);
        }
        return ResponseEntity.status(status).body(problema);
    }
}
