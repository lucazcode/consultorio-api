package br.com.consultorio.common.util;

import br.com.consultorio.common.constantes.RegrasNegocio;

/**
 * Utilitário puro para normalização e validação de CPF.
 */
public final class CpfUtils {

    private static final int PRIMEIRO_DIGITO_VERIFICADOR = 9;
    private static final int SEGUNDO_DIGITO_VERIFICADOR = 10;
    private static final int PESO_INICIAL_PRIMEIRO_DIGITO = 10;
    private static final int PESO_INICIAL_SEGUNDO_DIGITO = 11;
    private static final int MODULO_CPF = 11;
    private static final int FATOR_DIGITO = 10;

    private CpfUtils() {
    }

    /**
     * Remove máscara e mantém somente os dígitos do CPF.
     *
     * @param cpf CPF com ou sem máscara
     * @return CPF somente com dígitos, ou string vazia
     */
    public static String normalizar(String cpf) {
        return TextoUtils.somenteDigitos(cpf);
    }

    /**
     * Valida um CPF pelo dígito verificador, aceitando entrada com ou sem máscara.
     * Sequências repetidas, como {@code 11111111111}, são rejeitadas.
     *
     * @param cpf CPF a validar
     * @return {@code true} quando o CPF é válido
     */
    public static boolean isValid(String cpf) {
        String digitos = normalizar(cpf);
        if (digitos.length() != RegrasNegocio.TAMANHO_CPF || todosDigitosIguais(digitos)) {
            return false;
        }

        int primeiroDigito = calcularDigito(digitos, PRIMEIRO_DIGITO_VERIFICADOR,
                PESO_INICIAL_PRIMEIRO_DIGITO);
        int segundoDigito = calcularDigito(digitos, SEGUNDO_DIGITO_VERIFICADOR,
                PESO_INICIAL_SEGUNDO_DIGITO);

        return digitos.charAt(PRIMEIRO_DIGITO_VERIFICADOR) == Character.forDigit(primeiroDigito, FATOR_DIGITO)
                && digitos.charAt(SEGUNDO_DIGITO_VERIFICADOR) == Character.forDigit(segundoDigito, FATOR_DIGITO);
    }

    private static boolean todosDigitosIguais(String digitos) {
        char primeiro = digitos.charAt(0);
        for (int indice = 1; indice < digitos.length(); indice++) {
            if (digitos.charAt(indice) != primeiro) {
                return false;
            }
        }
        return true;
    }

    private static int calcularDigito(String digitos, int quantidade, int pesoInicial) {
        int soma = 0;
        for (int indice = 0; indice < quantidade; indice++) {
            soma += Character.digit(digitos.charAt(indice), FATOR_DIGITO) * (pesoInicial - indice);
        }
        int resto = (soma * FATOR_DIGITO) % MODULO_CPF;
        return resto == FATOR_DIGITO ? 0 : resto;
    }
}
