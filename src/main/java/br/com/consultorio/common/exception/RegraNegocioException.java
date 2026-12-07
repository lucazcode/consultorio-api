package br.com.consultorio.common.exception;

import java.util.List;

/**
 * Violação de uma regra de negócio que deve resultar em HTTP 400.
 */
public class RegraNegocioException extends RuntimeException {

    private final List<CampoErro> erros;

    public RegraNegocioException(String campo, String mensagem) {
        this(List.of(new CampoErro(campo, mensagem)));
    }

    public RegraNegocioException(List<CampoErro> erros) {
        super(erros.isEmpty() ? "Regra de negócio violada." : erros.getFirst().mensagem());
        this.erros = List.copyOf(erros);
    }

    public List<CampoErro> getErros() {
        return erros;
    }
}
