package br.com.consultorio.common.validation;

import br.com.consultorio.common.util.CpfUtils;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Implementação do validador de CPF. Valores nulos são aceitos para permitir que
 * {@code @NotBlank} produza a mensagem de obrigatoriedade.
 */
public class CpfValidator implements ConstraintValidator<Cpf, String> {

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext context) {
        if (valor == null) {
            return true;
        }
        return CpfUtils.isValid(valor);
    }
}
