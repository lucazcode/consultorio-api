package br.com.consultorio.common.util;

import br.com.consultorio.common.constantes.RegrasNegocio;

/**
 * Utilitário puro para normalização e validação de telefone brasileiro.
 */
public final class TelefoneUtils {

    private static final int TAMANHO_COM_CODIGO_PAIS_SEM_NONO = 12;
    private static final int TAMANHO_COM_CODIGO_PAIS_COM_NONO = 13;

    private TelefoneUtils() {
    }

    /**
     * Normaliza o telefone para somente dígitos. Quando o código do país (55) é informado,
     * ele é removido para que o armazenamento fique no padrão DDD + número.
     *
     * @param telefone telefone com ou sem máscara
     * @return telefone somente com dígitos, sem código do país
     */
    public static String normalizar(String telefone) {
        String digitos = TextoUtils.somenteDigitos(telefone);
        boolean possuiCodigoPais = digitos.length() == TAMANHO_COM_CODIGO_PAIS_SEM_NONO
                || digitos.length() == TAMANHO_COM_CODIGO_PAIS_COM_NONO;
        if (possuiCodigoPais && digitos.startsWith(RegrasNegocio.CODIGO_PAIS_BRASIL)) {
            return digitos.substring(RegrasNegocio.CODIGO_PAIS_BRASIL.length());
        }
        return digitos;
    }

    /**
     * Valida se o telefone, após normalização, possui 10 ou 11 dígitos.
     *
     * @param telefone telefone a validar
     * @return {@code true} quando o telefone é válido
     */
    public static boolean isValid(String telefone) {
        String digitos = normalizar(telefone);
        return digitos.length() >= RegrasNegocio.TAMANHO_TELEFONE_MINIMO
                && digitos.length() <= RegrasNegocio.TAMANHO_TELEFONE_MAXIMO;
    }
}
